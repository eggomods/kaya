package io.github.eggohito.kaya.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.ReloadableServerResources;

@Deprecated(forRemoval = true)
public final class ReloadableServerResourcesEvents {

	/**
	 *  <p>An event invoked <b>after</b> the postponed tags of data packs are applied. Postponed tags are applied after
	 *  a reload or after a server finishes initializing its data packs.</p>
	 *
	 *  <p><b>Use {@link ServerResourceLoadingEvents#FINISH} instead.</b></p>
	 */
	@Deprecated(forRemoval = true)
	public static final Event<AfterLoad> TAGS_UPDATED = EventFactory.createArrayBacked(
		AfterLoad.class,
		callbacks -> resources -> {

			for (var callback : callbacks) {
				callback.afterLoad(resources);
			}

		}
	);

	public interface AfterLoad {
		void afterLoad(ReloadableServerResources resources);
	}

}
