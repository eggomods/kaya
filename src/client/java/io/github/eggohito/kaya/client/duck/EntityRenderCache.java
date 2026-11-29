package io.github.eggohito.kaya.client.duck;

import io.github.eggohito.kaya.duck.internal.EntityCache;

/**
 *  <p>An interface injected to {@link net.minecraft.client.renderer.entity.state.EntityRenderState} for storing a
 *  reference to the entity being rendered, and a packed color value (for overriding colors)</p>
 *
 *  <p>Use {@link KayaSharedStateData} or {@code FabricRenderState} (in versions newer than 1.21.5) instead.</p>
 */
@Deprecated(forRemoval = true)
public interface EntityRenderCache extends EntityCache {

	default int kaya$getColor() {
		return -1;
	}

	default void kaya$setColor(int color) {

	}

}
