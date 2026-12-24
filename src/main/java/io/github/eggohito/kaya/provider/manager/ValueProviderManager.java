package io.github.eggohito.kaya.provider.manager;

import io.github.eggohito.kaya.manager.ContentManager;
import io.github.eggohito.kaya.manager.Managers;
import io.github.eggohito.kaya.provider.ValueProvider;
import io.github.eggohito.kaya.resource.DependencyList;
import net.minecraft.resources.ResourceLocation;

public interface ValueProviderManager<P extends ValueProvider<?>> extends ContentManager<ResourceLocation, P> {

	String kindNamespace();

	String kindType();

	ResourceLocation id();

	DependencyList dependencies();

	static <P extends ValueProvider<?>> ValueProviderManager<P> getInstance(ValueProvider.Kind<P> kind) {
		return Managers.INSTANCE.getOrThrow(kind.registryKey());
	}

	static ResourceLocation getId(ValueProvider.Kind<?> kind) {
		return kind.registryKey().location().withPrefix("manager/");
	}

}
