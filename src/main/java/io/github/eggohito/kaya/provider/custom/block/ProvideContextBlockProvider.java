package io.github.eggohito.kaya.provider.custom.block;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaBlockProviderTypes;
import io.github.eggohito.kaya.util.CachedBlock;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record ProvideContextBlockProvider(BlockProvider value, ContextParameterMap parameters) implements BlockProvider, ProvideContextValueProvider<CachedBlock, BlockProvider> {

	public static final MapCodec<ProvideContextBlockProvider> CODEC = ProvideContextValueProvider.mapCodec(BlockProvider.CODEC, ProvideContextBlockProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextBlockProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(BlockProvider.STREAM_CODEC, ProvideContextBlockProvider::new);

	@Override
	public @NotNull BlockProvider.Type<?> getType() {
		return KayaBlockProviderTypes.PROVIDE_CONTEXT;
	}

}
