package io.github.eggohito.kaya.provider.custom.vec3;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import io.github.eggohito.kaya.registry.provider.KayaVec3ProviderTypes;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public record ReferenceVec3Provider(ResourceLocation value) implements Vec3Provider, ReferenceValueProvider<Vec3, Vec3Provider> {

	public static final MapCodec<ReferenceVec3Provider> CODEC = ReferenceValueProvider.mapCodec(ReferenceVec3Provider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceVec3Provider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceVec3Provider::new);

	@Override
	public @NotNull Kind<Vec3Provider> referencedKind() {
		return KayaValueProviderKinds.VEC3;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<Vec3Provider>> referencedRegistryKey() {
		return KayaRegistryKeys.VEC3_PROVIDER;
	}

	@Override
	public @NotNull Vec3Provider.Type<?> getType() {
		return KayaVec3ProviderTypes.REFERENCE;
	}

}
