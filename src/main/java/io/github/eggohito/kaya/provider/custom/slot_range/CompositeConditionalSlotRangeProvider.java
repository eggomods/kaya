package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.CompositeConditionalValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record CompositeConditionalSlotRangeProvider(List<Entry<SlotRangeProvider>> entries, SlotRangeProvider defaultValue) implements SlotRangeProvider, CompositeConditionalValueProvider<SlotRangeAccess, SlotRangeProvider> {

	public static final MapCodec<CompositeConditionalSlotRangeProvider> CODEC = CompositeConditionalValueProvider.mapCodec(SlotRangeProvider.CODEC, CompositeConditionalSlotRangeProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, CompositeConditionalSlotRangeProvider> STREAM_CODEC = CompositeConditionalValueProvider.streamCodec(SlotRangeProvider.STREAM_CODEC, CompositeConditionalSlotRangeProvider::new);

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.COMPOSITE_CONDITIONAL;
	}

}
