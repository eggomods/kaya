package io.github.eggohito.kaya.provider.custom.number.floats;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.provider.custom.number.FloatProvider;
import io.github.eggohito.kaya.registry.provider.KayaFloatProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record ProvideContextFloatProvider(FloatProvider value, ContextParameterMap parameters) implements FloatProvider, ProvideContextValueProvider<Float, FloatProvider> {

	public static final MapCodec<ProvideContextFloatProvider> CODEC = ProvideContextValueProvider.mapCodec(FloatProvider.CODEC, ProvideContextFloatProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextFloatProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(FloatProvider.STREAM_CODEC, ProvideContextFloatProvider::new);

	@Override
	public @NotNull FloatProvider.Type<?> getType() {
		return KayaFloatProviderTypes.PROVIDE_CONTEXT;
	}

}
