package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.codec.KayaStreamCodecs;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.custom.block.BlockProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record FromBlockSlotRangeProvider(BlockProvider block, SlotRange range) implements SlotRangeProvider {

	public static final MapCodec<FromBlockSlotRangeProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		BlockProvider.CODEC.fieldOf("block").forGetter(FromBlockSlotRangeProvider::block),
		SlotRanges.CODEC.fieldOf("range").forGetter(FromBlockSlotRangeProvider::range)
	).apply(instance, FromBlockSlotRangeProvider::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, FromBlockSlotRangeProvider> STREAM_CODEC = StreamCodec.composite(
		BlockProvider.STREAM_CODEC, FromBlockSlotRangeProvider::block,
		KayaStreamCodecs.SLOT_RANGE, FromBlockSlotRangeProvider::range,
		FromBlockSlotRangeProvider::new
	);

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.FROM_BLOCK;
	}

	@Override
	public Optional<SlotRangeAccess> getValue(Context context) {
		return block().getValue(context.forChild(".block"))
			.flatMap(block -> Optional.ofNullable(block.entity()))
			.filter(Container.class::isInstance)
			.map(Container.class::cast)
			.map(container -> SlotRangeAccess.forContainer(container, range()));
	}

	@Override
	public void validate(ContextValidator validator) {
		SlotRangeProvider.super.validate(validator);
		block().validate(validator.forChild(".block"));
	}

}
