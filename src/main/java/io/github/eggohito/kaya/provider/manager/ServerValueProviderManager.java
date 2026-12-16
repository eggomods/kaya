package io.github.eggohito.kaya.provider.manager;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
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
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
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

	protected final String name;
	protected final Logger logger;

	@Getter
	private final String kindNamespace;
	@Getter
	private final String kindType;

	@Getter
	private final ResourceLocation id;
	@Getter
	private final DependencyList dependencies;

	private final ResourceLocation managerId;
	private volatile HolderLookup.Provider registries = RegistryAccess.EMPTY;

	protected final ValueProvider.Kind<P> kind;
	protected final JsonFileToIdConverter loader;

	protected final CustomPacketPayload.Type<ClientboundUpdateValueProvidersPacket> packetType;
	protected final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateValueProvidersPacket> packetCodec;

	protected ServerValueProviderManager(ValueProvider.Kind<P> kind, String prefix, String suffix) {

		ResourceLocation id = RegistryUtil.getId(KayaRegistries.VALUE_PROVIDER_KIND, kind);
		String kindType = TO_WHITESPACE_PATTERN.matcher(id.getPath()).replaceAll(" ");

		this.kindNamespace = id.getNamespace();
		this.kindType = kindType;

		this.name = kindType + " manager";
		this.logger = LoggerFactory.getLogger(prefix + WordUtils.capitalize(kindType).replace(" ", "") + suffix);
		this.id = id;
		this.dependencies = new DependencyList(id);
		this.managerId = id.withPrefix("manager/");

		id = kind.registryKey().location();

		this.kind = kind;
		this.loader = JsonFileToIdConverter.of(id.getNamespace() + "/" + id.getPath());

		this.packetType = new CustomPacketPayload.Type<>(this.managerId);
		this.packetCodec = this.createPacketCodec(kind);

	}

	public ServerValueProviderManager(String name, ValueProvider.Kind<P> kind) {

		ResourceLocation id = RegistryUtil.getId(KayaRegistries.VALUE_PROVIDER_KIND, kind);
		String kindType = TO_WHITESPACE_PATTERN.matcher(id.getPath()).replaceAll(" ");

		this.kindNamespace = id.getNamespace();
		this.kindType = kindType;

		this.name = name;
		this.logger = LoggerFactory.getLogger(name);
		this.id = id;
		this.dependencies = new DependencyList(id);
		this.managerId = id.withPrefix("manager/");

		id = kind.registryKey().location();

		this.kind = kind;
		this.loader = JsonFileToIdConverter.of(id.getNamespace() + "/" + id.getPath());

		this.packetType = new CustomPacketPayload.Type<>(this.managerId);
		this.packetCodec = this.createPacketCodec(kind);

	}

	public ServerValueProviderManager(ValueProvider.Kind<P> kind) {
		this(kind, "Server", "ProviderManager");
	}

	@Override
	public void init() {

		this.assertRegistered();

		PayloadTypeRegistry.playS2C().register(this.packetType, this.packetCodec);
		ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(this.getFabricId(), this::withRegistries);

		this.dependencies().add(PowerManager.ID);

		ServerPlayConnectionEvents.INIT.addPhaseOrdering(PowerManager.ID, this.getFabricId());
		ServerPlayConnectionEvents.INIT.register(this.getFabricId(), (handler, server) -> this.send(handler.player));

		ServerResourceLoadingEvents.RELOAD.addPhaseOrdering(PowerManager.ID, this.getFabricId());
		ServerResourceLoadingEvents.RELOAD.register(this.getFabricId(), (player, joined) -> {

			if (!joined) {
				this.send(player);
			}

		});

	}

	@Override
	public ResourceLocation getFabricId() {
		return managerId;
	}

	@Override
	public Collection<ResourceLocation> getFabricDependencies() {
		return this.dependencies().freezeAndGet();
	}

	@Override
	public @NotNull CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager, Executor backgroundExecutor, Executor gameExecutor) {
		return CompletableFuture.supplyAsync(() -> MiscUtil.collectJson(manager, this.loader, this.registries.createSerializationContext(JsonOps.INSTANCE), this.logger::error), backgroundExecutor)
			.thenCompose(barrier::wait)
			.thenAcceptAsync(this::apply, gameExecutor);
	}

	private StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateValueProvidersPacket> createPacketCodec(ValueProvider.Kind<P> kind) {
		StreamCodec<RegistryFriendlyByteBuf, Map<ResourceLocation, P>> contentsStreamCodec = ByteBufCodecs.map(Object2ObjectLinkedOpenHashMap::new, ResourceLocation.STREAM_CODEC, kind.streamCodec());
		return contentsStreamCodec.map(ClientboundUpdateValueProvidersPacket::new, ClientboundUpdateValueProvidersPacket::contents);
	}

	private ServerValueProviderManager<P> withRegistries(HolderLookup.Provider registries) {
		this.registries = registries;
		return this;
	}

	private void assertRegistered() {
		assert Managers.INSTANCE.contains(this.kind.registryKey()) : "Cannot initialize unregistered manager for %s providers (implemented by \"%s\")!".formatted(this.kindType, this.kindNamespace);
	}

	private void apply(Map<ResourceLocation, JsonWithSource> pending) {

		RegistryOps<JsonElement> ops = this.registries.createSerializationContext(JsonOps.INSTANCE);
		Map<ResourceLocation, P> builder = new Object2ObjectLinkedOpenHashMap<>();

		if (!pending.isEmpty()) {
			this.logger.info("Parsing {} providers (implemented by \"{}\") from data packs...", this.kindType, this.kindNamespace);
		}

		pending.forEach((id, jsonWithSource) -> {

			ResourceLocationUtil.setCurrent(id);
			this.kind.codec().parse(ops, jsonWithSource.json())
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
