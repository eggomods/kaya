package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.condition.Condition;
import io.github.eggohito.kaya.provider.ConditionalValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record ConditionalSlotRangeProvider(Condition condition, SlotRangeProvider onTrue, SlotRangeProvider onFalse) implements SlotRangeProvider, ConditionalValueProvider<SlotRangeAccess, SlotRangeProvider> {

	public static final MapCodec<ConditionalSlotRangeProvider> CODEC = ConditionalValueProvider.mapCodec(SlotRangeProvider.CODEC, ConditionalSlotRangeProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ConditionalSlotRangeProvider> STREAM_CODEC = ConditionalValueProvider.streamCodec(SlotRangeProvider.STREAM_CODEC, ConditionalSlotRangeProvider::new);

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.CONDITIONAL;
	}

}
