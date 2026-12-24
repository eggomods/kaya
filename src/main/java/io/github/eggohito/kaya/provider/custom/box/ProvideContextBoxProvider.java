package io.github.eggohito.kaya.provider.custom.box;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaBoxProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

public record ProvideContextBoxProvider(BoxProvider value, ContextParameterMap parameters) implements BoxProvider, ProvideContextValueProvider<AABB, BoxProvider> {

	public static final MapCodec<ProvideContextBoxProvider> CODEC = ProvideContextValueProvider.mapCodec(BoxProvider.CODEC, ProvideContextBoxProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextBoxProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(BoxProvider.STREAM_CODEC, ProvideContextBoxProvider::new);

	@Override
	public @NotNull BoxProvider.Type<?> getType() {
		return KayaBoxProviderTypes.PROVIDE_CONTEXT;
	}

}
