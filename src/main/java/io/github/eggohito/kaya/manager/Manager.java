package io.github.eggohito.kaya.manager;

import io.github.eggohito.kaya.mixin.access.ResourceKeyAccessor;
import io.github.eggohito.kaya.registry.manager.KayaManagerKeys;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public interface Manager {

	void init();

	static <M extends Manager> ResourceKey<M> createKey(ResourceLocation id) {
		return createKey(KayaManagerKeys.ROOT_ID, id);
	}

	static <M extends Manager> ResourceKey<M> createKey(ResourceLocation root, ResourceLocation id) {
		return ResourceKeyAccessor.callCreate(root, id);
	}

}
