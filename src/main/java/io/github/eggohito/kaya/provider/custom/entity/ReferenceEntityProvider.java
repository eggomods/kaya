package io.github.eggohito.kaya.provider.custom.entity;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaEntityProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public record ReferenceEntityProvider(ResourceLocation value) implements EntityProvider, ReferenceValueProvider<Entity, EntityProvider> {

	public static final MapCodec<ReferenceEntityProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceEntityProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceEntityProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceEntityProvider::new);

	@Override
	public @NotNull Kind<EntityProvider> referencedKind() {
		return KayaValueProviderKinds.ENTITY;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<EntityProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.ENTITY_PROVIDER;
	}

	@Override
	public @NotNull EntityProvider.Type<?> getType() {
		return KayaEntityProviderTypes.REFERENCE;
	}

}
