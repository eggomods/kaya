package io.github.eggohito.kaya.provider.custom.damage_source;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaDamageSourceProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.damagesource.DamageSource;
import org.jetbrains.annotations.NotNull;

public record ProvideContextDamageSourceProvider(DamageSourceProvider value, ContextParameterMap parameters) implements DamageSourceProvider, ProvideContextValueProvider<DamageSource, DamageSourceProvider> {

	public static final MapCodec<ProvideContextDamageSourceProvider> CODEC = ProvideContextValueProvider.mapCodec(DamageSourceProvider.CODEC, ProvideContextDamageSourceProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextDamageSourceProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(DamageSourceProvider.STREAM_CODEC, ProvideContextDamageSourceProvider::new);

	@Override
	public @NotNull DamageSourceProvider.Type<?> getType() {
		return KayaDamageSourceProviderTypes.PROVIDE_CONTEXT;
	}

}
