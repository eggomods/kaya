package io.github.eggohito.kaya.tag.manager;

import io.github.eggohito.kaya.manager.Manager;
import io.github.eggohito.kaya.manager.Managers;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.tag.NestedTag;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface NestedTagManager extends Manager<NestedTag<?>> {

	<T> NestedTag<T> getOrCreate(ResourceKey<? extends Registry<T>> registryKey);

	static NestedTagManager getInstance() {
		return Managers.INSTANCE.getOrThrow(KayaRegistryKeys.NESTED_TAG);
	}

}
