package io.github.eggohito.kaya.power.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.action.Action;
import io.github.eggohito.kaya.codec.KayaCodecs;
import io.github.eggohito.kaya.codec.KayaStreamCodecs;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.context.parameter.BlockContextParameter;
import io.github.eggohito.kaya.context.parameter.EntityContextParameter;
import io.github.eggohito.kaya.context.parameter.Vec3ContextParameter;
import io.github.eggohito.kaya.hud.element.HudElement;
import io.github.eggohito.kaya.power.Power;
import io.github.eggohito.kaya.power.custom.misc.CooldownPower;
import io.github.eggohito.kaya.provider.custom.number.IntProvider;
import io.github.eggohito.kaya.registry.KayaPowerTypes;
import io.github.eggohito.kaya.util.CachedBlock;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.*;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.BiConsumer;

public record CallbackVibrationListenedPower(HudElement hudElement, IntProvider cooldown, GameEventListener.DeliveryMode deliveryMode, Action onListenedAction, Optional<HolderSet<GameEvent>> vibration, IntProvider range, Properties properties) implements CooldownPower {

	public static final Vec3ContextParameter VIBRATION_POSITION = new Vec3ContextParameter(Kaya.id("vibration/position"));
	public static final BlockContextParameter VIBRATION_AFFECTED_BLOCK = new BlockContextParameter(Kaya.id("vibration/affected_block"));
	public static final EntityContextParameter VIBRATION_EMITTER = new EntityContextParameter(Kaya.id("vibration/emitter"));
	public static final EntityContextParameter VIBRATION_PROJECTILE_OWNER = new EntityContextParameter(Kaya.id("vibration/projectile_owner"));

	public static final MapCodec<CallbackVibrationListenedPower> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		CooldownPower.hudElementCodecBuilder(),
		CooldownPower.cooldownCodecBuilder(name -> IntProvider.clamped(1, Integer.MAX_VALUE).fieldOf(name)),
		KayaCodecs.DELIVERY_MODE.optionalFieldOf("delivery_mode", GameEventListener.DeliveryMode.UNSPECIFIED).forGetter(CallbackVibrationListenedPower::deliveryMode),
		Action.CODEC.fieldOf("on_listened_action").forGetter(CallbackVibrationListenedPower::onListenedAction),
		RegistryCodecs.homogeneousList(Registries.GAME_EVENT).optionalFieldOf("vibration").forGetter(CallbackVibrationListenedPower::vibration),
		IntProvider.clamped(1, Integer.MAX_VALUE).fieldOf("range").forGetter(CallbackVibrationListenedPower::cooldown),
		Power.propertiesCodecBuilder(true)
	).apply(instance, CallbackVibrationListenedPower::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, CallbackVibrationListenedPower> STREAM_CODEC = StreamCodec.composite(
		HudElement.STREAM_CODEC, CallbackVibrationListenedPower::hudElement,
		IntProvider.STREAM_CODEC, CallbackVibrationListenedPower::cooldown,
		KayaStreamCodecs.DELIVERY_MODE, CallbackVibrationListenedPower::deliveryMode,
		Action.STREAM_CODEC, CallbackVibrationListenedPower::onListenedAction,
		ByteBufCodecs.optional(ByteBufCodecs.holderSet(Registries.GAME_EVENT)), CallbackVibrationListenedPower::vibration,
		IntProvider.STREAM_CODEC, CallbackVibrationListenedPower::range,
		Properties.STREAM_CODEC, CallbackVibrationListenedPower::properties,
		CallbackVibrationListenedPower::new
	);

	@Override
	public Type<?> getType() {
		return KayaPowerTypes.CALLBACK_VIBRATION_LISTENED;
	}

	@Override
	public Power.Instance<?> createInstance() {
		return new Instance(this);
	}

	@Override
	public void validate(ContextValidator validator) {
		CooldownPower.super.validate(validator);
		onListenedAction().validate(validator.forChild(".on_listened_action"));
		range().validate(validator.forChild(".range"));
	}

	public static final class Instance extends CooldownPower.Instance<CallbackVibrationListenedPower> {

		private DynamicGameEventListener<Listener> dynamicListener;

		Instance(@NotNull CallbackVibrationListenedPower power) {
			super(power);
		}

		@Override
		public void onInit(Entity holder, boolean refreshed) {
			super.onInit(holder, refreshed);
			this.refreshDynamicListener(holder);
		}

		@Override
		public void onGranted(Entity holder) {
			super.onGranted(holder);
			this.refreshDynamicListener(holder);
		}

		@Override
		public void onRevoked(Entity holder) {
			super.onRevoked(holder);
			this.update(holder, DynamicGameEventListener::remove);
		}

		@Override
		public void onTick(Entity holder) {
			this.getOrCreateDynamicListener(holder).getListener().tick(holder.level());
		}

		@Override
		public boolean shouldTick(Entity holder) {
			return !holder.level().isClientSide();
		}

		public boolean doesApply(Context context, Holder<GameEvent> vibration) {
			return this.containsOrEmpty(vibration)
				&& this.canUse(context)
				&& this.isActive(context);
		}

		public int getRange(Entity holder) {
			return power.range().getInt(this.createContext(holder).forChild(".range"));
		}

		public void update(Entity holder, BiConsumer<DynamicGameEventListener<?>, ServerLevel> updater) {

			if (holder.level() instanceof ServerLevel serverLevel) {
				updater.accept(this.getOrCreateDynamicListener(holder), serverLevel);
			}

		}

		private DynamicGameEventListener<Listener> getOrCreateDynamicListener(Entity holder) {

			if (this.dynamicListener == null) {
				this.dynamicListener = new DynamicGameEventListener<>(new Listener(this, holder));
			}

			return this.dynamicListener;

		}

		private boolean containsOrEmpty(Holder<GameEvent> vibration) {
			return power().vibration().isEmpty()
				|| power().vibration().get().contains(vibration);
		}

		private void refreshDynamicListener(Entity holder) {
			this.dynamicListener = null;
			this.getOrCreateDynamicListener(holder);
		}

	}

	public static final class VibrationSubSystem implements VibrationSystem {

		private final CallbackVibrationListenedPower.Instance instance;
		private final Entity holder;

		private final Data data = new Data();
		private final User user = new User();

		private Optional<CachedBlock> affectedBlockCache = Optional.empty();

		private VibrationSubSystem(CallbackVibrationListenedPower.Instance instance, Entity holder) {
			this.instance = instance;
			this.holder = holder;
		}

		@Override
		public @NotNull Data getVibrationData() {
			return data;
		}

		@Override
		public @NotNull User getVibrationUser() {
			return user;
		}

		public final class User implements VibrationSystem.User {

			@Override
			public int getListenerRadius() {
				return instance.getRange(holder);
			}

			@Override
			public @NotNull PositionSource getPositionSource() {
				return new EntityPositionSource(holder, holder.getEyeHeight(holder.getPose()));
			}

			@Override
			public boolean canReceiveVibration(ServerLevel serverLevel, BlockPos blockPos, Holder<GameEvent> vibration, GameEvent.Context vibrationContext) {

				affectedBlockCache = Optional.ofNullable(vibrationContext.affectedState()).map(blockState -> new CachedBlock(blockPos, blockState, serverLevel.getBlockEntity(blockPos)));
				Context context = instance.createHolderContextBuilder(holder)
					.withRequired(VIBRATION_POSITION, blockPos.getCenter())
					.withNullable(VIBRATION_EMITTER, vibrationContext.sourceEntity())
					.withOptional(VIBRATION_AFFECTED_BLOCK, affectedBlockCache)
					.build(serverLevel);

				return instance.doesApply(context, vibration);

			}

			@Override
			public void onReceiveVibration(ServerLevel serverLevel, BlockPos blockPos, Holder<GameEvent> vibration, @Nullable Entity entity, @Nullable Entity projectileOwner, float distance) {

				Context context = instance.createHolderContextBuilder(holder)
					.withRequired(VIBRATION_POSITION, blockPos.getCenter())
					.withOptional(VIBRATION_AFFECTED_BLOCK, affectedBlockCache)
					.withNullable(VIBRATION_EMITTER, entity)
					.withNullable(VIBRATION_PROJECTILE_OWNER, projectileOwner)
					.build(serverLevel);

				instance.power().onListenedAction().execute(context.forChild(".on_listened_action"));
				instance.trigger(holder);

				affectedBlockCache = Optional.empty();

			}

		}

	}

	public static final class Listener extends VibrationSystem.Listener {

		@Getter
		private final VibrationSubSystem system;
		@Getter
		private final DeliveryMode deliveryMode;

		private Listener(VibrationSubSystem system) {
			super(system);
			this.system = system;
			this.deliveryMode = system.instance.power().deliveryMode();
		}

		private Listener(CallbackVibrationListenedPower.Instance instance, Entity holder) {
			this(new VibrationSubSystem(instance, holder));
		}

		public void tick(Level level) {
			VibrationSystem.Ticker.tick(level, this.system.getVibrationData(), this.system.getVibrationUser());
		}

	}

}
