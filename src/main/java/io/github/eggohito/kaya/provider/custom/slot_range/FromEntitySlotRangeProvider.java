package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.codec.KayaStreamCodecs;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.custom.entity.EntityProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record FromEntitySlotRangeProvider(EntityProvider entity, SlotRange range) implements SlotRangeProvider {

	public static final MapCodec<FromEntitySlotRangeProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		EntityProvider.CODEC.fieldOf("entity").forGetter(FromEntitySlotRangeProvider::entity),
		SlotRanges.CODEC.fieldOf("range").forGetter(FromEntitySlotRangeProvider::range)
	).apply(instance, FromEntitySlotRangeProvider::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, FromEntitySlotRangeProvider> STREAM_CODEC = StreamCodec.composite(
		EntityProvider.STREAM_CODEC, FromEntitySlotRangeProvider::entity,
		KayaStreamCodecs.SLOT_RANGE, FromEntitySlotRangeProvider::range,
		FromEntitySlotRangeProvider::new
	);

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.FROM_ENTITY;
	}

	@Override
	public Optional<SlotRangeAccess> getValue(Context context) {
		return entity().getValue(context.forChild(".entity")).map(entity -> SlotRangeAccess.forEntity(entity, range()));
	}

	@Override
	public void validate(ContextValidator validator) {
		SlotRangeProvider.super.validate(validator);
		entity().validate(validator.forChild(".entity"));
	}

}
