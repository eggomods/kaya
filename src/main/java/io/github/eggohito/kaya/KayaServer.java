package io.github.eggohito.kaya;

import io.github.eggohito.kaya.action.manager.ServerActionManager;
import io.github.eggohito.kaya.condition.manager.ServerConditionManager;
import io.github.eggohito.kaya.key.manager.ServerKeyStateManager;
import io.github.eggohito.kaya.manager.Managers;
import io.github.eggohito.kaya.power.manager.ServerPowerManager;
import io.github.eggohito.kaya.provider.manager.ServerValueProviderManager;
import io.github.eggohito.kaya.registry.KayaRegistries;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.tag.manager.ServerNestedTagManager;
import net.fabricmc.api.DedicatedServerModInitializer;

public final class KayaServer implements DedicatedServerModInitializer {

	@Override
	public void onInitializeServer() {
		registerManagers();
	}

	private static void registerManagers() {

		Managers.INSTANCE
			.register(KayaRegistryKeys.ACTION, new ServerActionManager())
			.register(KayaRegistryKeys.CONDITION, new ServerConditionManager())
			.register(KayaRegistryKeys.POWER, new ServerPowerManager())
			.register(KayaRegistryKeys.KEY_STATE, new ServerKeyStateManager())
			.register(KayaRegistryKeys.NESTED_TAG, new ServerNestedTagManager());

		for (var kind : KayaRegistries.VALUE_PROVIDER_KIND) {
			kind.registerManager(ServerValueProviderManager::new);
		}

	}

}
