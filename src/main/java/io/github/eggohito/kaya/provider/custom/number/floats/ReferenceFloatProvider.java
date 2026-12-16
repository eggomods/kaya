package io.github.eggohito.kaya.provider.custom.number.floats;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.provider.custom.number.FloatProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaFloatProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ReferenceFloatProvider(ResourceLocation value) implements FloatProvider, ReferenceValueProvider<Float, FloatProvider> {

	public static final MapCodec<ReferenceFloatProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceFloatProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceFloatProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceFloatProvider::new);

	@Override
	public @NotNull Kind<FloatProvider> referencedKind() {
		return KayaValueProviderKinds.FLOAT;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<FloatProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.FLOAT_PROVIDER;
	}

	@Override
	public @NotNull FloatProvider.Type<?> getType() {
		return KayaFloatProviderTypes.REFERENCE;
	}

}
