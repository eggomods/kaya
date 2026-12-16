package io.github.eggohito.kaya.provider.custom.nbt;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaNbtProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ReferenceNbtProvider(ResourceLocation value) implements NbtProvider, ReferenceValueProvider<Tag, NbtProvider> {

	public static final MapCodec<ReferenceNbtProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceNbtProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceNbtProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceNbtProvider::new);

	@Override
	public @NotNull Kind<NbtProvider> referencedKind() {
		return KayaValueProviderKinds.NBT;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<NbtProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.NBT_PROVIDER;
	}

	@Override
	public @NotNull NbtProvider.Type<?> getType() {
		return KayaNbtProviderTypes.REFERENCE;
	}

}
