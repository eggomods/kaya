package io.github.eggohito.kaya.provider.custom.effect;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaEffectProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.effect.MobEffectInstance;
import org.jetbrains.annotations.NotNull;

public record ProvideContextEffectProvider(EffectProvider value, ContextParameterMap parameters) implements EffectProvider, ProvideContextValueProvider<MobEffectInstance, EffectProvider> {

	public static final MapCodec<ProvideContextEffectProvider> CODEC = ProvideContextValueProvider.mapCodec(EffectProvider.CODEC, ProvideContextEffectProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextEffectProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(EffectProvider.STREAM_CODEC, ProvideContextEffectProvider::new);

	@Override
	public @NotNull EffectProvider.Type<?> getType() {
		return KayaEffectProviderTypes.PROVIDE_CONTEXT;
	}

}
