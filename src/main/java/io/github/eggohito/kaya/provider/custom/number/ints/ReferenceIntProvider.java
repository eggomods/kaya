package io.github.eggohito.kaya.provider.custom.number.ints;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.provider.custom.number.IntProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaIntProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ReferenceIntProvider(ResourceLocation value) implements IntProvider, ReferenceValueProvider<Integer, IntProvider> {

	public static final MapCodec<ReferenceIntProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceIntProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceIntProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceIntProvider::new);

	@Override
	public @NotNull Kind<IntProvider> referencedKind() {
		return KayaValueProviderKinds.INT;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<IntProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.INT_PROVIDER;
	}

	@Override
	public @NotNull IntProvider.Type<?> getType() {
		return KayaIntProviderTypes.REFERENCE;
	}

}
