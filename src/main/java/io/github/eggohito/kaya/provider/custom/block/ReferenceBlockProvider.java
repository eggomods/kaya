package io.github.eggohito.kaya.provider.custom.block;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaBlockProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import io.github.eggohito.kaya.util.CachedBlock;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ReferenceBlockProvider(ResourceLocation value) implements BlockProvider, ReferenceValueProvider<CachedBlock, BlockProvider> {

	public static final MapCodec<ReferenceBlockProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceBlockProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceBlockProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceBlockProvider::new);

	@Override
	public @NotNull Kind<BlockProvider> referencedKind() {
		return KayaValueProviderKinds.BLOCK;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<BlockProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.BLOCK_PROVIDER;
	}

	@Override
	public @NotNull BlockProvider.Type<?> getType() {
		return KayaBlockProviderTypes.REFERENCE;
	}

}
