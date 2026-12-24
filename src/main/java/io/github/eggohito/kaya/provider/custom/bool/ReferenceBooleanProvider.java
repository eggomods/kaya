package io.github.eggohito.kaya.provider.custom.bool;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaBooleanProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ReferenceBooleanProvider(ResourceLocation value) implements BooleanProvider, ReferenceValueProvider<Boolean, BooleanProvider> {

	public static final MapCodec<ReferenceBooleanProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceBooleanProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceBooleanProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceBooleanProvider::new);

	@Override
	public @NotNull Kind<BooleanProvider> referencedKind() {
		return KayaValueProviderKinds.BOOLEAN;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<BooleanProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.BOOLEAN_PROVIDER;
	}

	@Override
	public @NotNull BooleanProvider.Type<?> getType() {
		return KayaBooleanProviderTypes.REFERENCE;
	}

}
