package io.github.eggohito.kaya.provider.custom.direction;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaDirectionProviderTypes;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record ProvideContextDirectionProvider(DirectionProvider value, ContextParameterMap parameters) implements DirectionProvider, ProvideContextValueProvider<Direction, DirectionProvider> {

	public static final MapCodec<ProvideContextDirectionProvider> CODEC = ProvideContextValueProvider.mapCodec(DirectionProvider.CODEC, ProvideContextDirectionProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextDirectionProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(DirectionProvider.STREAM_CODEC, ProvideContextDirectionProvider::new);

	@Override
	public @NotNull DirectionProvider.Type<?> getType() {
		return KayaDirectionProviderTypes.PROVIDE_CONTEXT;
	}

}
