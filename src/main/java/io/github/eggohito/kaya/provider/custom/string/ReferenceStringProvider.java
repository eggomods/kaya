package io.github.eggohito.kaya.provider.custom.string;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaStringProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ReferenceStringProvider(ResourceLocation value) implements StringProvider, ReferenceValueProvider<String, StringProvider> {

	public static final MapCodec<ReferenceStringProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceStringProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceStringProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceStringProvider::new);

	@Override
	public @NotNull Kind<StringProvider> referencedKind() {
		return KayaValueProviderKinds.STRING;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<StringProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.STRING_PROVIDER;
	}

	@Override
	public @NotNull StringProvider.Type<?> getType() {
		return KayaStringProviderTypes.REFERENCE;
	}

}
