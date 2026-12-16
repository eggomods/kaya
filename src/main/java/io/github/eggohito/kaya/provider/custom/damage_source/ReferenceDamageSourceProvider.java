package io.github.eggohito.kaya.provider.custom.damage_source;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaDamageSourceProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import org.jetbrains.annotations.NotNull;

public record ReferenceDamageSourceProvider(ResourceLocation value) implements DamageSourceProvider, ReferenceValueProvider<DamageSource, DamageSourceProvider> {

	public static final MapCodec<ReferenceDamageSourceProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceDamageSourceProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceDamageSourceProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceDamageSourceProvider::new);

	@Override
	public @NotNull Kind<DamageSourceProvider> referencedKind() {
		return KayaValueProviderKinds.DAMAGE_SOURCE;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<DamageSourceProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.DAMAGE_SOURCE_PROVIDER;
	}

	@Override
	public @NotNull DamageSourceProvider.Type<?> getType() {
		return KayaDamageSourceProviderTypes.REFERENCE;
	}

}
