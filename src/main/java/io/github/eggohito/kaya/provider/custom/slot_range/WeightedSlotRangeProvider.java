package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.WeightedValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.random.WeightedList;
import org.jetbrains.annotations.NotNull;

public record WeightedSlotRangeProvider(WeightedList<SlotRangeProvider> entries) implements SlotRangeProvider, WeightedValueProvider<SlotRangeAccess, SlotRangeProvider> {

	public static final MapCodec<WeightedSlotRangeProvider> CODEC = WeightedValueProvider.mapCodec(SlotRangeProvider.CODEC, WeightedSlotRangeProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, WeightedSlotRangeProvider> STREAM_CODEC = WeightedValueProvider.streamCodec(SlotRangeProvider.STREAM_CODEC, WeightedSlotRangeProvider::new);

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.WEIGHTED;
	}

}
