package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.custom.slot.SlotProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record SingletonSlotRangeProvider(SlotProvider slot) implements SlotRangeProvider {

	public static final MapCodec<SingletonSlotRangeProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
		.group(SlotProvider.CODEC.fieldOf("slot").forGetter(SingletonSlotRangeProvider::slot))
		.apply(instance, SingletonSlotRangeProvider::new)
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, SingletonSlotRangeProvider> STREAM_CODEC = StreamCodec.composite(
		SlotProvider.STREAM_CODEC, SingletonSlotRangeProvider::slot,
		SingletonSlotRangeProvider::new
	);

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.SINGLETON;
	}

	@Override
	public Optional<SlotRangeAccess> getValue(Context context) {
		return slot()
			.getValue(context.forChild(".slot"))
			.map(SlotRangeAccess::singleton);
	}

	@Override
	public void validate(ContextValidator validator) {
		SlotRangeProvider.super.validate(validator);
	    slot().validate(validator.forChild(".slot"));
	}

}
