package io.github.eggohito.kaya.provider.custom.slot;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.SlotAccess;
import org.jetbrains.annotations.NotNull;

public record ProvideContextSlotProvider(SlotProvider value, ContextParameterMap parameters) implements SlotProvider, ProvideContextValueProvider<SlotAccess, SlotProvider> {

	public static final MapCodec<ProvideContextSlotProvider> CODEC = ProvideContextValueProvider.mapCodec(SlotProvider.CODEC, ProvideContextSlotProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextSlotProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(SlotProvider.STREAM_CODEC, ProvideContextSlotProvider::new);

	@Override
	public @NotNull SlotProvider.Type<?> getType() {
		return KayaSlotProviderTypes.PROVIDE_CONTEXT;
	}

}
