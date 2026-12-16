package io.github.eggohito.kaya.condition.manager;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import io.github.eggohito.kaya.condition.Condition;
import io.github.eggohito.kaya.event.ServerResourceLoadingEvents;
import io.github.eggohito.kaya.manager.AbstractContentManager;
import io.github.eggohito.kaya.network.packet.clientbound.ClientboundUpdateConditionsPacket;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.resource.json.JsonFileToIdConverter;
import io.github.eggohito.kaya.resource.json.JsonWithSource;
import io.github.eggohito.kaya.util.MiscUtil;
import io.github.eggohito.kaya.util.ResourceLocationUtil;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@ApiStatus.Internal
@ApiStatus.NonExtendable
public class ServerConditionManager extends AbstractContentManager<ResourceLocation, Condition> implements ConditionManager, IdentifiableResourceReloadListener {

	private static final Logger LOGGER = LogUtils.getLogger();

	private final JsonFileToIdConverter loader = JsonFileToIdConverter.registry(KayaRegistryKeys.CONDITION);
	private volatile HolderLookup.Provider registries = RegistryAccess.EMPTY;

	@Override
	public ResourceLocation getFabricId() {
		return ID;
	}

	@Override
	public Collection<ResourceLocation> getFabricDependencies() {
		return DEPENDENCIES.freezeAndGet();
	}

	@Override
	public @NotNull CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager, Executor backgroundExecutor, Executor gameExecutor) {
		return CompletableFuture.supplyAsync(() -> MiscUtil.collectJson(manager, loader, this.registries.createSerializationContext(JsonOps.INSTANCE), LOGGER::error), backgroundExecutor)
			.thenCompose(barrier::wait)
			.thenAcceptAsync(this::apply, gameExecutor);
	}

	@Override
	public void init() {

		ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(ID, this::withRegistries);
		ServerPlayConnectionEvents.INIT.register(ID, (handler, server) -> this.send(handler.player));

		ServerResourceLoadingEvents.RELOAD.register(ID, (player, joined) -> {

			if (!joined) {
				this.send(player);
			}

		});

	}

	private ServerConditionManager withRegistries(@NotNull HolderLookup.Provider registries) {
		this.registries = registries;
		return this;
	}

	private void send(ServerPlayer recipient) {
		ServerPlayNetworking.send(recipient, new ClientboundUpdateConditionsPacket(this.contents));
	}

	private void apply(Map<ResourceLocation, JsonWithSource> pending) {

		RegistryOps<JsonElement> ops = this.registries.createSerializationContext(JsonOps.INSTANCE);
		Map<ResourceLocation, Condition> builder = new Object2ObjectLinkedOpenHashMap<>();

		if (!pending.isEmpty()) {
			LOGGER.info("Parsing conditions from data packs...");
		}

		pending.forEach((id, jsonWithSource) -> {

			ResourceLocationUtil.setCurrent(id);
			MiscUtil.handleResult(
				Condition.CODEC.parse(ops, jsonWithSource.json()),
				condition -> builder.put(id, condition),
				warning -> LOGGER.warn("Found warning(s) while parsing condition \"{}\" from data pack [{}]: {}", id, jsonWithSource.source(), warning),
				error -> LOGGER.error("Error trying to parse condition \"{}\" from data pack [{}] (skipping): {}", id, jsonWithSource.source(), error)
			);

			ResourceLocationUtil.setCurrent(null);

		});

		this.contents = ImmutableMap.copyOf(builder);

		if (!this.contents.isEmpty()) {
			LOGGER.info("Finished parsing conditions from data packs. Parsed {} condition(s)", this.contents.size());
		}

	}

	@Override
	public String toString() {
		return "Condition manager";
	}

}
