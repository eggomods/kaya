package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record ProvideContextSlotRangeProvider(SlotRangeProvider value, ContextParameterMap parameters) implements SlotRangeProvider, ProvideContextValueProvider<SlotRangeAccess, SlotRangeProvider> {

	public static final MapCodec<ProvideContextSlotRangeProvider> CODEC = ProvideContextValueProvider.mapCodec(SlotRangeProvider.CODEC, ProvideContextSlotRangeProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextSlotRangeProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(SlotRangeProvider.STREAM_CODEC, ProvideContextSlotRangeProvider::new);

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.PROVIDE_CONTEXT;
	}

}
