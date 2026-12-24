package io.github.eggohito.kaya.provider.custom.entity;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaEntityProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public record ProvideContextEntityProvider(EntityProvider value, ContextParameterMap parameters) implements EntityProvider, ProvideContextValueProvider<Entity, EntityProvider> {

	public static final MapCodec<ProvideContextEntityProvider> CODEC = ProvideContextValueProvider.mapCodec(EntityProvider.CODEC, ProvideContextEntityProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextEntityProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(EntityProvider.STREAM_CODEC, ProvideContextEntityProvider::new);

	@Override
	public @NotNull EntityProvider.Type<?> getType() {
		return KayaEntityProviderTypes.PROVIDE_CONTEXT;
	}

}
