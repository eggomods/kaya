package io.github.eggohito.kaya.provider.custom.nbt;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaNbtProviderTypes;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record ProvideContextNbtProvider(NbtProvider value, ContextParameterMap parameters) implements NbtProvider, ProvideContextValueProvider<Tag, NbtProvider> {

	public static final MapCodec<ProvideContextNbtProvider> CODEC = ProvideContextValueProvider.mapCodec(NbtProvider.CODEC, ProvideContextNbtProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextNbtProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(NbtProvider.STREAM_CODEC, ProvideContextNbtProvider::new);

	@Override
	public @NotNull NbtProvider.Type<?> getType() {
		return KayaNbtProviderTypes.PROVIDE_CONTEXT;
	}

}
