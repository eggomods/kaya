package io.github.eggohito.kaya.provider.custom.bool;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaBooleanProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record ProvideContextBooleanProvider(BooleanProvider value, ContextParameterMap parameters) implements BooleanProvider, ProvideContextValueProvider<Boolean, BooleanProvider> {

	public static final MapCodec<ProvideContextBooleanProvider> CODEC = ProvideContextValueProvider.mapCodec(BooleanProvider.CODEC, ProvideContextBooleanProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextBooleanProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(BooleanProvider.STREAM_CODEC, ProvideContextBooleanProvider::new);

	@Override
	public @NotNull BooleanProvider.Type<?> getType() {
		return KayaBooleanProviderTypes.PROVIDE_CONTEXT;
	}

}
