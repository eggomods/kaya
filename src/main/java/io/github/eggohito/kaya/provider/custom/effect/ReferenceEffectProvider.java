package io.github.eggohito.kaya.provider.custom.effect;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaEffectProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import org.jetbrains.annotations.NotNull;

public record ReferenceEffectProvider(ResourceLocation value) implements EffectProvider, ReferenceValueProvider<MobEffectInstance, EffectProvider> {

	public static final MapCodec<ReferenceEffectProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceEffectProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceEffectProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceEffectProvider::new);

	@Override
	public @NotNull Kind<EffectProvider> referencedKind() {
		return KayaValueProviderKinds.EFFECT;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<EffectProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.EFFECT_PROVIDER;
	}

	@Override
	public @NotNull EffectProvider.Type<?> getType() {
		return KayaEffectProviderTypes.REFERENCE;
	}

}
