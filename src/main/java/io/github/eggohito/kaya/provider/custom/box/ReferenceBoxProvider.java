package io.github.eggohito.kaya.provider.custom.box;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaBoxProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

public record ReferenceBoxProvider(ResourceLocation value) implements BoxProvider, ReferenceValueProvider<AABB, BoxProvider> {

	public static final MapCodec<ReferenceBoxProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceBoxProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceBoxProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceBoxProvider::new);

	@Override
	public @NotNull Kind<BoxProvider> referencedKind() {
		return KayaValueProviderKinds.BOX;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<BoxProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.BOX_PROVIDER;
	}

	@Override
	public @NotNull BoxProvider.Type<?> getType() {
		return KayaBoxProviderTypes.REFERENCE;
	}

}
