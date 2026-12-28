package io.github.eggohito.kaya.provider.custom.slot_range;

import com.google.common.collect.AbstractIterator;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidatable;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.custom.slot.SlotProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.SlotAccess;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.ListIterator;
import java.util.Optional;

public record CompositeSlotRangeProvider(List<SlotProvider> slots) implements SlotRangeProvider {

	public static final MapCodec<CompositeSlotRangeProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
		.group(ExtraCodecs.nonEmptyList(SlotProvider.CODEC.listOf()).fieldOf("slots").forGetter(CompositeSlotRangeProvider::slots))
		.apply(instance, CompositeSlotRangeProvider::new)
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, CompositeSlotRangeProvider> STREAM_CODEC = StreamCodec.composite(
		SlotProvider.STREAM_CODEC.apply(ByteBufCodecs.list()), CompositeSlotRangeProvider::slots,
		CompositeSlotRangeProvider::new
	);

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.COMPOSITE;
	}

	@Override
	public Optional<SlotRangeAccess> getValue(Context context) {
		return Optional.of(this.create(context));
	}

	@Override
	public void validate(ContextValidator validator) {
		SlotRangeProvider.super.validate(validator);
		ContextValidatable.validate(slots(), validator, value -> ".slots[" + value + "]");
	}

	private SlotRangeAccess create(Context context) {
		return () -> new AbstractIterator<>() {

			final ListIterator<SlotProvider> iterator = slots().listIterator();

			@Override
			protected SlotAccess computeNext() {

				while (iterator.hasNext()) {

					int index = iterator.nextIndex();
					SlotProvider provider = iterator.next();

					Optional<SlotAccess> slot = provider.getValue(context.forChild(".slots[" + index + "]"));

					if (slot.isPresent()) {
						return slot.get();
					}

				}

				return endOfData();

			}

		};
	}

}
