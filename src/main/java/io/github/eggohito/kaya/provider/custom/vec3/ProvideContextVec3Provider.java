package io.github.eggohito.kaya.provider.custom.vec3;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaVec3ProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public record ProvideContextVec3Provider(Vec3Provider value, ContextParameterMap parameters) implements Vec3Provider, ProvideContextValueProvider<Vec3, Vec3Provider> {

	public static final MapCodec<ProvideContextVec3Provider> CODEC = ProvideContextValueProvider.mapCodec(Vec3Provider.CODEC, ProvideContextVec3Provider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextVec3Provider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(Vec3Provider.STREAM_CODEC, ProvideContextVec3Provider::new);

	@Override
	public @NotNull Vec3Provider.Type<?> getType() {
		return KayaVec3ProviderTypes.PROVIDE_CONTEXT;
	}

}
