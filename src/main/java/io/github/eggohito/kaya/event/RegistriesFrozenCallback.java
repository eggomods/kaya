package io.github.eggohito.kaya.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@FunctionalInterface
public interface RegistriesFrozenCallback {

	Event<RegistriesFrozenCallback> EVENT = EventFactory.createArrayBacked(
		RegistriesFrozenCallback.class,
		callbacks -> () -> {

			for (var callback : callbacks) {
				callback.onFrozen();
			}

		}
	);

	void onFrozen();

}
