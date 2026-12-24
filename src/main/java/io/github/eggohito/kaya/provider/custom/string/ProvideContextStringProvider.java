package io.github.eggohito.kaya.provider.custom.string;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaStringProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record ProvideContextStringProvider(StringProvider value, ContextParameterMap parameters) implements StringProvider, ProvideContextValueProvider<String, StringProvider> {

	public static final MapCodec<ProvideContextStringProvider> CODEC = ProvideContextValueProvider.mapCodec(StringProvider.CODEC, ProvideContextStringProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextStringProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(StringProvider.STREAM_CODEC, ProvideContextStringProvider::new);

	@Override
	public @NotNull StringProvider.Type<?> getType() {
		return KayaStringProviderTypes.PROVIDE_CONTEXT;
	}

}
