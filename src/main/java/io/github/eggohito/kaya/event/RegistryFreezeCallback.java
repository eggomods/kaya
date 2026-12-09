package io.github.eggohito.kaya.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

@FunctionalInterface
public interface RegistryFreezeCallback {

	Event<RegistryFreezeCallback> EVENT = EventFactory.createArrayBacked(
		RegistryFreezeCallback.class,
		callbacks -> key -> {

			for (var callback : callbacks) {
				callback.onFrozen(key);
			}

		}
	);

	void onFrozen(ResourceKey<? extends Registry<?>> key);

}
