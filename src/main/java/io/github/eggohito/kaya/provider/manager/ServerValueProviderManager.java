package io.github.eggohito.kaya.provider.manager;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import io.github.eggohito.kaya.event.ServerResourceLoadingEvents;
import io.github.eggohito.kaya.manager.AbstractContentManager;
import io.github.eggohito.kaya.manager.Managers;
import io.github.eggohito.kaya.power.manager.PowerManager;
import io.github.eggohito.kaya.provider.ValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistries;
import io.github.eggohito.kaya.resource.DependencyList;
import io.github.eggohito.kaya.resource.json.JsonFileToIdConverter;
import io.github.eggohito.kaya.resource.json.JsonWithSource;
import io.github.eggohito.kaya.util.MiscUtil;
import io.github.eggohito.kaya.util.RegistryUtil;
import io.github.eggohito.kaya.util.ResourceLocationUtil;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.WordUtils;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;

@Accessors(fluent = true)
@ApiStatus.Internal
@ApiStatus.NonExtendable
public class ServerValueProviderManager<P extends ValueProvider<?>> extends AbstractContentManager<ResourceLocation, P> implements ValueProviderManager<P>, IdentifiableResourceReloadListener {

	private static final Pattern TO_WHITESPACE_PATTERN = Pattern.compile("[._\\-/]");

	private final String name;
	private final Logger logger;

	@Getter
	private final String kindNamespace;
	@Getter
	private final String kindType;

	@Getter
	private final ResourceLocation id;
	@Getter
	private final DependencyList dependencies;

	protected final ValueProvider.Kind<P> kind;
	protected final JsonFileToIdConverter loader;

	protected final CustomPacketPayload.Type<ClientboundUpdateValueProvidersPacket> packetType;
	protected final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateValueProvidersPacket> packetCodec;

	private volatile DynamicOps<JsonElement> ops = JsonOps.INSTANCE;

	protected ServerValueProviderManager(ValueProvider.Kind<P> kind, String prefix, String suffix) {

		ResourceLocation kindId = RegistryUtil.getId(KayaRegistries.VALUE_PROVIDER_KIND, kind);
		String kindType = TO_WHITESPACE_PATTERN.matcher(kindId.getPath()).replaceAll(" ");

		this.name = StringUtils.capitalize(kindType + " provider manager");
		this.logger = LoggerFactory.getLogger(prefix + WordUtils.capitalize(kindType).replace(" ", "") + suffix);

		this.kindNamespace = kindId.getNamespace();
		this.kindType = kindType;

		ResourceKey<? extends Registry<P>> registryKey = kind.registryKey();
		ResourceLocation id = ValueProviderManager.getId(kind);

		this.id = id;
		this.dependencies = Util.make(new DependencyList(id), dependencies -> dependencies.add(PowerManager.ID));

		this.kind = kind;
		this.loader = JsonFileToIdConverter.registry(registryKey);

		this.packetType = new CustomPacketPayload.Type<>(id);
		this.packetCodec = this.createPacketCodec(kind);

	}

	public ServerValueProviderManager(String name, ValueProvider.Kind<P> kind) {

		ResourceLocation kindId = RegistryUtil.getId(KayaRegistries.VALUE_PROVIDER_KIND, kind);
		String kindType = TO_WHITESPACE_PATTERN.matcher(kindId.getPath()).replaceAll(" ");

		this.name = StringUtils.capitalize(name);
		this.logger = LoggerFactory.getLogger(name);

		this.kindNamespace = kindId.getNamespace();
		this.kindType = kindType;

		ResourceKey<? extends Registry<P>> registryKey = kind.registryKey();
		ResourceLocation id = ValueProviderManager.getId(kind);

		this.id = id;
		this.dependencies = Util.make(new DependencyList(id), dependencies -> dependencies.add(PowerManager.ID));

		this.kind = kind;
		this.loader = JsonFileToIdConverter.registry(registryKey);

		this.packetType = new CustomPacketPayload.Type<>(id);
		this.packetCodec = this.createPacketCodec(kind);

	}

	public ServerValueProviderManager(ValueProvider.Kind<P> kind) {
		this(kind, "Server", "ProviderManager");
	}

	@Override
	public void init() {

		this.assertRegistered();

		PayloadTypeRegistry.playS2C().register(this.packetType, this.packetCodec);
		ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(this.id(), this::withRegistries);

		ServerPlayConnectionEvents.INIT.addPhaseOrdering(PowerManager.ID, this.id());
		ServerPlayConnectionEvents.INIT.register(this.id(), (handler, server) -> this.send(handler.player));

		ServerResourceLoadingEvents.RELOAD.addPhaseOrdering(PowerManager.ID, this.id());
		ServerResourceLoadingEvents.RELOAD.register(this.id(), (player, joined) -> {

			if (!joined) {
				this.send(player);
			}

		});

	}

	@Override
	public ResourceLocation getFabricId() {
		return this.id();
	}

	@Override
	public Collection<ResourceLocation> getFabricDependencies() {
		return this.dependencies().freezeAndGet();
	}

	@Override
	public @NotNull CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager, Executor backgroundExecutor, Executor gameExecutor) {
		return CompletableFuture.supplyAsync(() -> MiscUtil.collectJson(manager, this.loader, this.ops, this.logger::error), backgroundExecutor)
			.thenCompose(barrier::wait)
			.thenAcceptAsync(this::apply, gameExecutor);
	}

	private StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateValueProvidersPacket> createPacketCodec(ValueProvider.Kind<P> kind) {
		StreamCodec<RegistryFriendlyByteBuf, Map<ResourceLocation, P>> contentsStreamCodec = ByteBufCodecs.map(Object2ObjectLinkedOpenHashMap::new, ResourceLocation.STREAM_CODEC, kind.streamCodec());
		return contentsStreamCodec.map(ClientboundUpdateValueProvidersPacket::new, ClientboundUpdateValueProvidersPacket::contents);
	}

	private ServerValueProviderManager<P> withRegistries(HolderLookup.Provider registries) {
		this.ops = registries.createSerializationContext(JsonOps.INSTANCE);
		return this;
	}

	private void assertRegistered() {
		assert Managers.INSTANCE.contains(this.kind.registryKey()) : "Cannot initialize unregistered manager for %s providers (implemented by \"%s\")!".formatted(this.kindType, this.kindNamespace);
	}

	private void apply(Map<ResourceLocation, JsonWithSource> pending) {

		Map<ResourceLocation, P> builder = new Object2ObjectLinkedOpenHashMap<>();

		if (!pending.isEmpty()) {
			this.logger.info("Parsing {} providers (implemented by \"{}\") from data packs...", this.kindType, this.kindNamespace);
		}

		pending.forEach((id, jsonWithSource) -> {

			ResourceLocationUtil.setCurrent(id);
			this.kind.codec().parse(this.ops, jsonWithSource.json())
				.ifSuccess(provider -> builder.put(id, provider))
				.ifError(error -> this.logger.error("Error trying to parse {} provider from data pack [{}] (skipping): {}", this.kindType, jsonWithSource.source(), error.message()));

			ResourceLocationUtil.setCurrent(null);

		});

		this.contents = ImmutableMap.copyOf(builder);

		if (!this.contents.isEmpty()) {
			this.logger.info("Finished parsing %1$s providers from data packs. Parsed %2$s %1$s provider(s)".formatted(this.kindType, this.size()));
		}

	}

	private void send(ServerPlayer recipient) {

		if (!this.contents.isEmpty()) {
			ServerPlayNetworking.send(recipient, new ClientboundUpdateValueProvidersPacket(this.contents));
		}

	}

	@Override
	public String toString() {
		return name;
	}

	@AllArgsConstructor(access = AccessLevel.PRIVATE)
	@Accessors(fluent = true)
	protected class ClientboundUpdateValueProvidersPacket implements CustomPacketPayload {

		@Getter
		private final Map<ResourceLocation, P> contents;

		@Override
		public @NotNull Type<? extends CustomPacketPayload> type() {
			return ServerValueProviderManager.this.packetType;
		}

	}

}
