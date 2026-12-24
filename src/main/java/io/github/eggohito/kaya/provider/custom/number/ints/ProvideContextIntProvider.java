package io.github.eggohito.kaya.provider.custom.number.ints;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.provider.custom.number.IntProvider;
import io.github.eggohito.kaya.registry.provider.KayaIntProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record ProvideContextIntProvider(IntProvider value, ContextParameterMap parameters) implements IntProvider, ProvideContextValueProvider<Integer, IntProvider> {

	public static final MapCodec<ProvideContextIntProvider> CODEC = ProvideContextValueProvider.mapCodec(IntProvider.CODEC, ProvideContextIntProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextIntProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(IntProvider.STREAM_CODEC, ProvideContextIntProvider::new);

	@Override
	public @NotNull IntProvider.Type<?> getType() {
		return KayaIntProviderTypes.PROVIDE_CONTEXT;
	}

}
