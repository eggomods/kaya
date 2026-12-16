package io.github.eggohito.kaya;

import io.github.eggohito.kaya.client.action.manager.ClientActionManager;
import io.github.eggohito.kaya.client.condition.manager.ClientConditionManager;
import io.github.eggohito.kaya.client.duck.internal.ClientCommandStorageHolder;
import io.github.eggohito.kaya.client.integration.ClientConfigIntegrations;
import io.github.eggohito.kaya.client.integration.PowerClientIntegrations;
import io.github.eggohito.kaya.client.key.manager.ClientKeyStateManager;
import io.github.eggohito.kaya.client.power.manager.ClientPowerManager;
import io.github.eggohito.kaya.client.tag.manager.ClientNestedTagManager;
import io.github.eggohito.kaya.client.util.registry.KayaAtlases;
import io.github.eggohito.kaya.client.util.registry.KayaHudElementRenderers;
import io.github.eggohito.kaya.duck.internal.PowerRecipeDisplayHolder;
import io.github.eggohito.kaya.manager.Managers;
import io.github.eggohito.kaya.network.KayaClientboundPacketListener;
import io.github.eggohito.kaya.network.packet.clientbound.ClientboundClearCachedLogsPacket;
import io.github.eggohito.kaya.provider.manager.ClientValueProviderManager;
import io.github.eggohito.kaya.registry.KayaColorResolvers;
import io.github.eggohito.kaya.registry.KayaRegistries;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ColorResolverRegistry;

public final class KayaClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {

		registerManagers();
		KayaClientboundPacketListener.init();

		PowerClientIntegrations.registerAll();
		ClientConfigIntegrations.init();

		KayaAtlases.registerAll();
		KayaColorResolvers.registerAll(ColorResolverRegistry::register);

		KayaHudElementRenderers.registerAll();

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			((ClientCommandStorageHolder) client).kaya$clear();
			((PowerRecipeDisplayHolder) client).kaya$setPowerIdsByIndex(new Int2ObjectOpenHashMap<>());
		});

		ClientPlayNetworking.registerGlobalReceiver(ClientboundClearCachedLogsPacket.TYPE, (payload, context) -> clearCachedLogs());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clearCachedLogs());

	}

	private static void clearCachedLogs() {
		Kaya.CACHED_LOGS.clear();
	}

	private static void registerManagers() {

		Managers.INSTANCE
			.register(KayaRegistryKeys.ACTION, new ClientActionManager())
			.register(KayaRegistryKeys.CONDITION, new ClientConditionManager())
			.register(KayaRegistryKeys.POWER, new ClientPowerManager())
			.register(KayaRegistryKeys.KEY_STATE, new ClientKeyStateManager())
			.register(KayaRegistryKeys.NESTED_TAG, new ClientNestedTagManager());

		for (var kind : KayaRegistries.VALUE_PROVIDER_KIND) {
			kind.registerManager(ClientValueProviderManager::new);
		}

	}

}
