package io.github.eggohito.kaya.attachment.entity;

import com.google.common.collect.*;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.codec.KayaCodecs;
import io.github.eggohito.kaya.codec.KayaStreamCodecs;
import io.github.eggohito.kaya.mixin.access.EntityAccessor;
import io.github.eggohito.kaya.power.Power;
import io.github.eggohito.kaya.power.PowerHolder;
import io.github.eggohito.kaya.power.PowerIdentifier;
import io.github.eggohito.kaya.power.entity.Powers;
import io.github.eggohito.kaya.power.manager.PowerManager;
import io.github.eggohito.kaya.registry.attachment.KayaEntityAttachments;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.event.Level;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

@SuppressWarnings("UnstableApiUsage")
public record PowersAttachment(ImmutableMap<PowerIdentifier, Power.Instance<?>> instances, ImmutableSetMultimap<PowerIdentifier, ResourceLocation> sources, Optional<String> decodingErrors) {

	public static final PowersAttachment EMPTY = new PowersAttachment();

	public static final Codec<PowersAttachment> CODEC = new Codec<>() {

		@Override
		public <T> DataResult<Pair<PowersAttachment, T>> decode(DynamicOps<T> ops, T input) {
			return Entry.LIST_CODEC.parse(ops, input).flatMap(entries -> unpack(ops, entries)).map(attachment -> Pair.of(attachment, input));
		}

		@Override
		public <T> DataResult<T> encode(PowersAttachment input, DynamicOps<T> ops, T prefix) {
			return input.pack(ops).flatMap(packed -> Entry.LIST_CODEC.encode(packed, ops, prefix));
		}

	};

	public static final StreamCodec<RegistryFriendlyByteBuf, PowersAttachment> STREAM_CODEC = new StreamCodec<>() {

		private static final StreamCodec<RegistryFriendlyByteBuf, Optional<List<Entry>>> OPTIONAL_ENTRIES_CODEC = ByteBufCodecs.optional(Entry.LIST_STREAM_CODEC);

		@Override
		public @NotNull PowersAttachment decode(RegistryFriendlyByteBuf buf) {
			RegistryOps<Tag> ops = buf.registryAccess().createSerializationContext(NbtOps.INSTANCE);
			return OPTIONAL_ENTRIES_CODEC.decode(buf).flatMap(self -> unpack(ops, self).resultOrPartial()).orElse(EMPTY);
		}

		@Override
		public void encode(RegistryFriendlyByteBuf buf, PowersAttachment input) {
			RegistryOps<Tag> ops = buf.registryAccess().createSerializationContext(NbtOps.INSTANCE);
			OPTIONAL_ENTRIES_CODEC.encode(buf, input.pack(ops).resultOrPartial());
		}

	};

	public PowersAttachment(ImmutableMap<PowerIdentifier, Power.Instance<?>> instances, ImmutableSetMultimap<PowerIdentifier, ResourceLocation> sources) {
		this(instances, sources, Optional.empty());
	}

	private PowersAttachment() {
		this(ImmutableMap.of(), ImmutableSetMultimap.of(), Optional.empty());
	}

	@Override
	public @NotNull String toString() {
		return "PowersAttachment[%s]".formatted(this == EMPTY ? "EMPTY" : "instances=%s, sources=%s, decodingErrors=%s".formatted(instances(), sources(), decodingErrors()));
	}

	private <T> DataResult<List<Entry>> pack(DynamicOps<T> ops) {

		Set<Entry> entries = new ObjectLinkedOpenHashSet<>();
		DataResult<Unit> identity = DataResult.success(Unit.INSTANCE);

		for (var instanceEntry : instances.entrySet()) {

			PowerIdentifier id = instanceEntry.getKey();
			Power.Instance<?> instance = instanceEntry.getValue();

			Set<ResourceLocation> sources = this.sources.get(id);
			DataResult<T> encodedData = instance.encodeData(ops);

			T data = encodedData.mapOrElse(Function.identity(), error -> ops.emptyMap());
			identity = identity.apply2stable((unit, t) -> unit, encodedData);

			Entry packed = new Entry(id, instance.power().getType(), sources, new Dynamic<>(ops, data));
			entries.add(packed);

		}

		ImmutableList<Entry> entriesAsList = ImmutableList.copyOf(entries);
		return identity.map(unit -> entriesAsList)
			.setPartial(entriesAsList)
			.map(Function.identity());

	}

	private void invokeCallback(PowerIdentifier id, Consumer<Power.Instance<?>> callback) {

		Power.Instance<?> instance = this.instances().get(id);

		if (instance != null) {
			callback.accept(instance);
		}

	}

	public static void onChanged(@NotNull Entity holder, @Nullable PowersAttachment oldValue, @Nullable PowersAttachment newValue) {

		//  if there's an old value but no new value, it means the attachment was removed
		if (oldValue != null && newValue == null) {

			for (var instance : oldValue.instances().values()) {
				instance.onRevoked(holder);
				instance.onRemoved(holder);
			}

		}

		//  if there's no old value and there's a new value, it means the attachment was initialized
		else if (oldValue == null && newValue != null) {

			for (var instance : newValue.instances().values()) {

				//  only invoke the granted/added callbacks if the entity hasn't been ticked for the first time yet
				// (which will be the case if it's newly spawned)
				if (!((EntityAccessor) holder).isFirstTick()) {
					instance.onGranted(holder);
					instance.onAdded(holder);
				}

				instance.onInit(holder, false);

			}

		}

		//  if both old and new values are present, it means the attachment was changed
		else if (oldValue != null) {

			//  collect and iterate through all instances that were "refreshed"
			//  (e.g: revoked/granted back since the /reload command was executed)
			Set<Map.Entry<PowerIdentifier, Power.Instance<?>>> refreshed = Sets.difference(oldValue.instances().entrySet(), newValue.instances().entrySet());
			refreshed.forEach(entry -> newValue.invokeCallback(entry.getKey(), instance -> instance.onInit(holder, true)));

			//  collect and iterate through all instances that were granted/revoked
			//  (added/removed to the entity for the first/last time respectively)
			Set<PowerIdentifier> revoked = Sets.difference(oldValue.instances().keySet(), newValue.instances().keySet());
			Set<PowerIdentifier> granted = Sets.difference(newValue.instances().keySet(), oldValue.instances().keySet());

			revoked.forEach(id -> oldValue.invokeCallback(id, instance -> instance.onRevoked(holder)));
			granted.forEach(id -> newValue.invokeCallback(id, instance -> instance.onGranted(holder)));

			//  collect and iterate through all instances that were added/removed
			//  (added/removed to the entity with a different source)
			Set<Map.Entry<PowerIdentifier, ResourceLocation>> removed = Sets.difference(oldValue.sources().entries(), newValue.sources().entries());
			Set<Map.Entry<PowerIdentifier, ResourceLocation>> added = Sets.difference(newValue.sources().entries(), oldValue.sources().entries());

			removed.forEach(entry -> oldValue.invokeCallback(entry.getKey(), instance -> instance.onRemoved(holder)));
			added.forEach(entry -> newValue.invokeCallback(entry.getKey(), instance -> instance.onAdded(holder)));

		}

	}

	//  TODO:   Pass the identity as the result since decoding/encoding data attachments in FAPI in version
	//          26.1.x now promotes its partial result
	/**
	 *  <p>Enforce partial result as success result since FAPI doesn't allow partial results when serializing data
	 *  attachments (yet?)</p>
	 *
	 *  <p>Also cache the errors encountered during decoding to be logged at a later point with the context of the
	 *  attachment target (which in this case, is an {@link net.minecraft.world.entity.Entity})</p>
	 */
	private static <T> DataResult<PowersAttachment> unpack(DynamicOps<T> ops, List<Entry> entries) {

		Object2ObjectMap<PowerIdentifier, Power.Instance<?>> instancesMap = new Object2ObjectLinkedOpenHashMap<>();
		SetMultimap<PowerIdentifier, ResourceLocation> sourcesMap = LinkedHashMultimap.create();

		DataResult<Unit> identity = DataResult.success(Unit.INSTANCE);

		for (var entry : entries) {

			PowerIdentifier powerId = entry.id();
			DataResult<PowerHolder<?>> powerResult = PowerManager.getInstance().getAsResult(powerId);

			identity = identity.apply2stable((unit, power) -> unit, powerResult);

			if (powerResult.isError()) {
				continue;
			}

			Power power = powerResult.getOrThrow().value();
			Power.Instance<?> instance = power.createInstance();

			Dynamic<T> data = entry.data().convert(ops);
			Set<ResourceLocation> sources = entry.sources();

			if (Objects.equals(entry.type(), power.getType())) {
				identity = identity.apply2stable((identityUnit, decodeUnit) -> identityUnit, instance.decodeData(ops, data.getValue()));
			}

			else {
				identity = identity.apply2stable((unit, o) -> unit, DataResult.error(() -> "Could not transfer old data of %s, as it is now using a different type!".formatted(entry.id().asDisplayString(false))));
			}

			instancesMap.put(powerId, instance);
			sourcesMap.putAll(powerId, sources);

		}

		PowersAttachment result = new PowersAttachment(ImmutableMap.copyOf(instancesMap), ImmutableSetMultimap.copyOf(sourcesMap), identity.error().map(DataResult.Error::message));
		return DataResult.success(result);

	}

	//  TODO:   Remove this once the codebase has been ported to 26.1.x since decoding/encoding data attachments
	//          in FAPI in that version promotes its partial result
	private static void onLoad(Entity entity, ServerLevel serverLevel) {

		PowersAttachment attachment = entity.getAttached(KayaEntityAttachments.POWERS);

		if (attachment != null) {
			attachment.decodingErrors().ifPresent(errors -> Kaya.logOnce(Level.WARN, "Found error(s) while decoding powers attachment on entity %s: %s".formatted(entity.getName().getString(), errors)));
		}

	}

	record Entry(PowerIdentifier id, Power.Type<?> type, Set<ResourceLocation> sources, Dynamic<?> data) {

		public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			PowerIdentifier.CODEC.fieldOf("id").forGetter(Entry::id),
			Power.Type.CODEC.fieldOf("type").forGetter(Entry::type),
			KayaCodecs.NON_EMPTY_IDENTIFIER_SET.fieldOf("sources").forGetter(Entry::sources),
			Codec.PASSTHROUGH.fieldOf("data").forGetter(Entry::data)
		).apply(instance, Entry::new));

		public static final Codec<List<Entry>> LIST_CODEC = CODEC.listOf();

		public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
			PowerIdentifier.STREAM_CODEC, Entry::id,
			Power.Type.STREAM_CODEC, Entry::type,
			KayaStreamCodecs.NON_EMPTY_IDENTIFIER_SET, Entry::sources,
			KayaStreamCodecs.REGISTRY_PASSTHROUGH, Entry::data,
			Entry::new
		);

		public static final StreamCodec<RegistryFriendlyByteBuf, List<Entry>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

	}

	static {
		ServerEntityEvents.ENTITY_LOAD.register(Powers.ID, PowersAttachment::onLoad);
	}

}
