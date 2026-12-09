package io.github.eggohito.kaya.power;

import com.mojang.datafixers.Products;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.condition.Condition;
import io.github.eggohito.kaya.context.*;
import io.github.eggohito.kaya.context.parameter.ContextParameter;
import io.github.eggohito.kaya.network.packet.clientbound.ClientboundUpdatePowerDataPacket;
import io.github.eggohito.kaya.power.entity.Powers;
import io.github.eggohito.kaya.power.manager.PowerManager;
import io.github.eggohito.kaya.provider.custom.bool.BooleanProvider;
import io.github.eggohito.kaya.provider.custom.bool.ConstantBooleanProvider;
import io.github.eggohito.kaya.registry.KayaRegistries;
import io.github.eggohito.kaya.util.MiscUtil;
import io.github.eggohito.kaya.util.Reporter;
import io.github.eggohito.kaya.util.alias.FixedRegistryAlias;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraft.Util;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * 	<p>A power gives a certain "ability" to an entity upon being granted. As for what kind of "ability" it provides will
 * 	depend on the implementation (see: {@link Instance}) of the power itself.</p>
 */
public interface Power extends ContextUser {

	String TYPE_KEY = "type";

	MapCodec<Power> MAP_CODEC = Type.CODEC.dispatchMap(TYPE_KEY, Power::getType, Type::mapCodec);

	Codec<Power> CODEC = MAP_CODEC.codec();

	StreamCodec<RegistryFriendlyByteBuf, Power> STREAM_CODEC = Type.STREAM_CODEC.dispatch(Power::getType, Type::streamCodec);

	Type<?> getType();

	Instance<?> createInstance();

	Properties properties();

	default Component name() {
		return properties().name();
	}

	default Component description() {
		return properties().description();
	}

	default Optional<Condition> activeCondition() {
		return properties().activeCondition();
	}

	default boolean canBePartiallyParsed() {
		return false;
	}

	@Override
	default void validate(ContextValidator validator) {
		properties().validate(validator);
	}

	static <P extends Power> RecordCodecBuilder<P, Properties> propertiesCodecBuilder(boolean withCondition) {

		MapCodec<Properties> mapCodec = withCondition
			? Properties.MAP_CODEC
			: Properties.NO_CONDITION_MAP_CODEC;

		return mapCodec.forGetter(Power::properties);

	}

	static <P extends Power> Products.P1<RecordCodecBuilder.Mu<P>, Properties> addPropertiesField(RecordCodecBuilder.Instance<P> instance, boolean withCondition) {
		return instance.group(propertiesCodecBuilder(withCondition));
	}

	record Properties(Component name, Component description, BooleanProvider hidden, Optional<Condition> activeCondition) implements ContextValidatable {

		public static final MapCodec<Properties> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> addFields(instance)
			.and(Condition.CODEC.optionalFieldOf("active_condition").forGetter(Properties::activeCondition))
			.apply(instance, Properties::new)
		);

		public static final MapCodec<Properties> NO_CONDITION_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> addFields(instance)
			.apply(instance, (name, description, hidden) -> new Properties(name, description, hidden, Optional.empty()))
		);

		public static final StreamCodec<RegistryFriendlyByteBuf, Properties> STREAM_CODEC = StreamCodec.composite(
			ComponentSerialization.STREAM_CODEC, Properties::name,
			ComponentSerialization.STREAM_CODEC, Properties::description,
			BooleanProvider.STREAM_CODEC, Properties::hidden,
			ByteBufCodecs.optional(Condition.STREAM_CODEC), Properties::activeCondition,
			Properties::new
		);

		@Override
		public void validate(ContextValidator validator) {
			hidden().validate(validator.forChild(".hidden"));
			activeCondition().ifPresent(activeCondition -> activeCondition.validate(validator.forChild(".active_condition")));
		}

		public boolean hidden(Context context) {
			return hidden().getBoolean(context.forChild(".hidden"));
		}

		public boolean active(Context context) {
			return activeCondition()
				.map(activeCondition -> activeCondition.test(context.forChild(".active_condition")))
				.orElse(true);
		}

		private static Products.P3<RecordCodecBuilder.Mu<Properties>, Component, Component, BooleanProvider> addFields(RecordCodecBuilder.Instance<Properties> instance) {
			return instance.group(
				ComponentSerialization.CODEC.optionalFieldOf("name", Component.empty()).forGetter(Properties::name),
				ComponentSerialization.CODEC.optionalFieldOf("description", Component.empty()).forGetter(Properties::description),
				BooleanProvider.CODEC.optionalFieldOf("hidden", ConstantBooleanProvider.FALSE).forGetter(Properties::hidden)
			);
		}

	}

	/**
	 * 	<p>The class is responsible for providing the functionality of a power. An instance of this class is created
	 * 	every time a power is granted to an entity to ensure that each instance is unique to each entity.</p>
	 *
	 * 	<p>The uniqueness of each instance is especially relevant for storing data.</p>
	 */
	@Accessors(fluent = true)
	@Getter
	abstract class Instance<P extends Power> implements ContextUser {

		protected final PowerIdentifier id;
		protected final P power;

		protected Instance(@NotNull P power) {
			this.id = PowerManager.getInstance().getKeyAsResult(power).getOrThrow(error -> new IllegalStateException("Tried to create an instance of an unregistered power!"));
			this.power = power;
		}

		@Override
		public Set<ContextParameter<?>> getRequiredParameters() {
			return power.getRequiredParameters();
		}

		@Override
		public void validate(ContextValidator validator) {
			power.validate(validator);
		}

		/**
		 *
		 * @param holder the holder of the power
		 * @return a simple context builder that contains the
		 * {@link io.github.eggohito.kaya.registry.context.KayaContextParameters#THIS_ENTITY kaya:this_entity} context
		 * parameter that refers to {@code holder}
		 */
		public Context.Builder createHolderContextBuilder(Entity holder) {
			return ContextHelper.builderForEntity(holder).withReporter(new Reporter("{\"" + this.id() + "\"}"));
		}

		/**
		 * @param holder the holder of the power
		 * @return a simple context that contains the
		 * {@link io.github.eggohito.kaya.registry.context.KayaContextParameters#THIS_ENTITY kaya:this_entity} context
		 * parameter that refers to {@code holder}
		 */
		public Context createHolderContext(Entity holder) {
			return this.createHolderContextBuilder(holder).build(holder.level());
		}

		/**
		 * Synchronize the data of this power to the client.
		 * @param holder the holder of the power
		 */
		public final void syncData(Entity holder) {

			if (!Powers.has(holder) || (holder instanceof LivingEntity living && living.isDeadOrDying())) {
				return;
			}

			Level level = holder.level();
			RegistryOps<Tag> ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);

			if (!PowerManager.getInstance().contains(id)) {
				Kaya.LOGGER.warn("Couldn't sync data of unregistered {} from entity {}!", id.asDisplayString(false), holder.getName().getString());
			}

			else if (level.isClientSide()) {
				Kaya.LOGGER.warn("Couldn't sync data of {} from entity {} in the client!", id.asDisplayString(false), holder.getName().getString());
			}

			else {
				MiscUtil.handleResult(
					this.encodeData(ops),
					tag -> MiscUtil.broadcastCustomToAll(holder, () -> new ClientboundUpdatePowerDataPacket(holder.getId(), id, tag)),
					warning -> Kaya.LOGGER.warn("Found warnings while encoding data of {} on entity {}: {}", id.asDisplayString(false), holder.getName().getString(), warning),
					error -> Kaya.LOGGER.error("Could not encode and send data of {} on entity {} (skipping): {}", id.asDisplayString(false), holder.getName().getString(), error)
				);
			}

		}

		/**
		 * Encodes the data of the power generically.
		 *
		 * <h2>Usage</h2>
		 * The data can be encoded using a {@link MapCodec} or be encoded manually by using {@link Codec} and providing
		 * a field in the {@code prefix}.
		 *
		 * <h2>Examples</h2>
		 * <h3>With a map codec</h3>
		 * <pre>{@code
		 * private static final MapCodec<Long> POINTS_CODEC = Codec.LONG.fieldOf("points");
		 *
		 * private long points = 0;
		 *
		 * @Override
		 * public <O> RecordBuilder<O> encodeData(DynamicOps<O> ops, RecordBuilder<O> prefix) {
		 *     return POINTS_CODEC.encode(this.points, ops, prefix);
		 * }
		 * }</pre>
		 *
		 * <h3>Manually</h3>
		 * <pre>{@code
		 * private long points = 0;
		 *
		 * @Override
		 * public <O> RecordBuilder<O> encodeData(DynamicOps<O> ops, RecordBuilder<O> prefix) {
		 *     return prefix.add("points", Codec.LONG.encodeStart(ops, this.points));
		 * }
		 * }</pre>
		 *
		 * @param ops the {@linkplain DynamicOps ops} to be used for encoding
		 * @param prefix the output to encode to
		 * @param <O> the type of the output, as dictated by the {@code ops}
		 *
		 * @return the {@code prefix} with the value of the fields encoded in
		 */
		public <O> RecordBuilder<O> encodeData(DynamicOps<O> ops, RecordBuilder<O> prefix) {
			return prefix;
		}

		public final <O> DataResult<O> encodeData(DynamicOps<O> ops) {
			return this.encodeData(ops, ops.mapBuilder()).build(ops.empty());
		}

		/**
		 * Decodes the data of the power generically.
		 *
		 * <h2>Usage</h2>
		 * <p>The data can be decoded using a {@link MapCodec}. If the decoding process fails, an error will
		 * be displayed in the output log, unless you set a partial/default value (via {@link DataResult#setPartial(Object)}),
		 * in which case, only a warning will be displayed.</p>
		 *
		 * <p>To actually apply the changes from the decoded data, you will need to set the values of the fields used
		 * by the instance in this method, and {@linkplain DataResult#map(Function) map} the result to {@link Unit}
		 * after.</p>
		 *
		 * <h2>Examples:</h2>
		 * <h3>With map codec</h3>
		 * <pre>{@code
		 * private static final MapCodec<Long> POINTS_CODEC = Codec.LONG.fieldOf("points");
		 *
		 * private long points = 0;
		 *
		 * @Override
		 * public <I> DataResult<Unit> decodeData(DynamicOps<I> ops, MapLike<I> mapInput) {
		 *     return POINTS_CODEC.decode(ops, mapInput) // Decode the points from the input
		 *         .map(value -> this.points = value) // Set the value of the 'points' field accordingly
		 *         .map(ignored -> Unit.INSTANCE); // Map the result to unit as required by the method's return type
		 * }
		 *
		 * }</pre>
		 *
		 * <h3>With partial/default value</h3>
		 * <pre>{@code
		 * private static final MapCodec<Long> POINTS_CODEC = Codec.LONG.fieldOf("points").setPartial(() -> 100L);
		 *
		 * private long points = 0;
		 *
		 * @Override
		 * public <I> DataResult<Unit> decodeData(DynamicOps<I> ops, MapLike<I> mapInput) {
		 *
		 *     //  Decode the points from the input. If it errs, the codec will automatically provide a partial value
		 *     DataResult<Long> pointsResult = POINTS_CODEC
		 *         .decode(ops, mapInput)
		 *         .mapError(error -> "Could not decode points, using 100 as default: " + error);
		 *
		 *     // Set the value of the 'points' field accordingly.
		 *     // This is safe since it's guaranteed that the result either has a value or a partial value
		 *     this.points = pointsResult.getPartialOrThrow();
		 *
		 *     //  Map the result to unit as required by the method's return type
		 *     return pointsResult.map(ignored -> Unit.INSTANCE);
		 *
		 * }
		 * }</pre>
		 *
		 * <h3>Manually</h3>
		 * <pre>{@code
		 * private long points = 0;
		 *
		 * @Override
		 * public <I> DataResult<Unit> decodeData(DynamicOps<I> ops, MapLike<I> mapInput) {
		 *
		 *     // Get the element from the "points" field
		 *     I element = mapInput.get("points");
		 *
		 *     //  Check if it actually exists before decoding it
		 *     if (element == null) {
		 *         return DataResult.error(() -> "Key 'points' is not present in map: " + mapInput);
		 *     }
		 *
		 *     //  Decode the element from the "points" field
		 *     DataResult<Long> pointsResult = Codec.LONG.parse(ops, element);
		 *
		 *     //  Check if the decoding result was a success/has a partial value
		 *     if (pointsResult.hasResultOrPartial()) {
		 *         this.points = pointsResult.getPartialOrThrow();
		 *     }
		 *
		 *     //  Map the result to unit as required by the method's return type
		 *     return pointsResult.map(ignored -> Unit.INSTANCE);
		 *
		 * }
		 * }</pre>
		 *
		 * @param ops the {@linkplain DynamicOps ops} to be used for decoding
		 * @param mapInput the input to decode
		 * @param <I> the type of the input, as dictated by the {@code ops}
		 *
		 * @return a {@linkplain Unit unit} {@linkplain DataResult data result}
		 */
		public <I> DataResult<Unit> decodeData(DynamicOps<I> ops, MapLike<I> mapInput) {
			return DataResult.success(Unit.INSTANCE);
		}

		public final <I> DataResult<Unit> decodeData(DynamicOps<I> ops, I input) {
			return ops.getMap(input).flatMap(mapInput -> this.decodeData(ops, mapInput));
		}

		/**
		 *  <p>Invoked when the power is granted.</p>
		 *
		 *  @param holder the holder of the power
		 */
		public void onAdded(Entity holder) {

		}

		/**
		 *  <p>Invoked when the power is granted for the first time.</p>
		 *
		 *  @param holder the holder of the power
		 */
		public void onGranted(Entity holder) {

		}

		/**
		 *  <p>Invoked when the power is revoked.</p>
		 *
		 *  @param holder the holder of the power
		 */
		public void onRemoved(Entity holder) {

		}

		/**
		 *  <p>Invoked when the power is revoked from {@code holder} for the last time.</p>
		 *
		 *  @param holder the holder of the power
		 *  @apiNote This will <b>not</b> be invoked when the power attachment of {@code holder} is initialized
		 */
		public void onRevoked(Entity holder) {

		}

		/**
		 *  <p>Invoked when the {@code holder} is a {@linkplain net.minecraft.world.entity.player.Player player}
		 *  that respawned.</p>
		 *
		 *  @param holder the holder of the power
		 */
		public void onRespawned(Entity holder) {

		}

		/**
		 *  <p>Invoked every tick in both the client and the server if {@link #shouldTick(Entity)} is true.</p>
		 *
		 *  @param holder the holder of the power
		 */
		public void onTick(Entity holder) {

		}

		/**
		 *  <p>Invoked when the power attachment of {@code holder} is initialized, which can happen in one of the
		 *  following scenarios:</p>
		 *
		 *  <ul>
		 *      <li>The attachment was set when the entity was loaded.</li>
		 *      <li>The {@link net.minecraft.server.commands.ReloadCommand /reload} command was executed.</li>
		 *  </ul>
		 *
		 *  @param holder the holder of the power attachment (and to an extent, this instance)
		 *  @param refreshed whether the {@code /reload} command was executed
		 */
		public void onInit(Entity holder, boolean refreshed) {

			if (!refreshed) {
				this.onInit(holder); //  FIXME: emulated old behavior. remove me!!
			}

		}

		/**
		 *  Use {@link #onInit(Entity, boolean)} instead.
		 */
		@Deprecated(forRemoval = true)
		public void onInit(Entity holder) {

		}

		/**
		 *  @param holder the holder of the power
		 *  @return whether the power's data should be unmodifiable by commands (such as {@link net.minecraft.server.commands.data.DataCommands /data})
		 */
		public boolean isImmutable(Entity holder) {
			return true;
		}

		/**
		 *  @param holder the holder of the power
		 *  @return whether {@link #onTick(Entity)} should be invoked every tick
		 */
		public boolean shouldTick(Entity holder) {
			return false;
		}

		/**
		 *  @param context the context to evaluate
		 *  @return whether the power should be considered "active"
		 *
		 *  @see Properties#active(Context)
		 */
		public boolean isActive(Context context) {
			return power.properties().active(context);
		}

	}

	record Type<P extends Power>(ContextValidator.Parameters parameters, MapCodec<P> mapCodec, StreamCodec<RegistryFriendlyByteBuf, P> streamCodec) {

		public static final FixedRegistryAlias<Type<?>> ALIASES = FixedRegistryAlias.of(KayaRegistries.POWER_TYPE, Kaya.GLOBAL_ALIASES);

		public static final Codec<Type<?>> CODEC = ALIASES.createCodec(Kaya.MOD_NAMESPACE);

		public static final StreamCodec<RegistryFriendlyByteBuf, Type<?>> STREAM_CODEC = ALIASES.createRegistryStreamCodec();

		@Override
		public @NotNull String toString() {
			return Util.getRegisteredName(KayaRegistries.POWER_TYPE, this);
		}

	}

}
