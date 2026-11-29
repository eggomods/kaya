package io.github.eggohito.kaya.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.level.ServerPlayer;

public final class ServerResourceLoadingEvents {

	public static final Event<Reload> RELOAD = EventFactory.createArrayBacked(
		Reload.class,
		callbacks -> (player, joined) -> {

			for (var callback : callbacks) {
				callback.onReload(player, joined);
			}

		}
	);

	public static final Event<Finish> FINISH = EventFactory.createArrayBacked(
		Finish.class,
		callbacks -> resources -> {

			for (var callback : callbacks) {
				callback.onFinish(resources);
			}

		}
	);

	/**
	 *  <p>Similar to Fabric's {@link net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents}, except this
	 *  is called <b>after</b> tags and recipes are sent to a player.</p>
	 *
	 *  <p>Especially useful if resources from custom resource reloaders require tags and recipes to be decoded from
	 *  the client.</p>
	 */
	public interface Reload {
		void onReload(ServerPlayer player, boolean joined);
	}

	/**
	 *  <p>This is called <b>after</b> the contents of tags are bound via
	 *  {@link ReloadableServerResources#updateStaticRegistryTags()}.</p>
	 *
	 *  <p>Contents of tags are bound after a reload or after a server finished initializing its data packs.</p>
	 */
	public interface Finish {
		void onFinish(ReloadableServerResources resources);
	}

}
