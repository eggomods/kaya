package io.github.eggohito.kaya.provider.custom.direction;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaDirectionProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ReferenceDirectionProvider(ResourceLocation value) implements DirectionProvider, ReferenceValueProvider<Direction, DirectionProvider> {

	public static final MapCodec<ReferenceDirectionProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceDirectionProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceDirectionProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceDirectionProvider::new);

	@Override
	public @NotNull Kind<DirectionProvider> referencedKind() {
		return KayaValueProviderKinds.DIRECTION;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<DirectionProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.DIRECTION_PROVIDER;
	}

	@Override
	public @NotNull DirectionProvider.Type<?> getType() {
		return KayaDirectionProviderTypes.REFERENCE;
	}

}
