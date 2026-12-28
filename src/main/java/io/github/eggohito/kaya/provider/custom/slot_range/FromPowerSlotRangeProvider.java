package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.codec.KayaStreamCodecs;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.power.PowerIdentifier;
import io.github.eggohito.kaya.power.custom.misc.InventoryPower;
import io.github.eggohito.kaya.power.entity.Powers;
import io.github.eggohito.kaya.provider.custom.entity.EntityProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.util.OptionalUtil;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record FromPowerSlotRangeProvider(PowerIdentifier power, EntityProvider entity, SlotRange range) implements SlotRangeProvider {

	public static final MapCodec<FromPowerSlotRangeProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		PowerIdentifier.CODEC.fieldOf("power").forGetter(FromPowerSlotRangeProvider::power),
		EntityProvider.CODEC.fieldOf("entity").forGetter(FromPowerSlotRangeProvider::entity),
		SlotRanges.CODEC.fieldOf("range").forGetter(FromPowerSlotRangeProvider::range)
	).apply(instance, FromPowerSlotRangeProvider::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, FromPowerSlotRangeProvider> STREAM_CODEC = StreamCodec.composite(
		PowerIdentifier.STREAM_CODEC, FromPowerSlotRangeProvider::power,
		EntityProvider.STREAM_CODEC, FromPowerSlotRangeProvider::entity,
		KayaStreamCodecs.SLOT_RANGE, FromPowerSlotRangeProvider::range,
		FromPowerSlotRangeProvider::new
	);

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.FROM_POWER;
	}

	@Override
	public Optional<SlotRangeAccess> getValue(Context context) {
		return entity().getValue(context.forChild(".entity"))
			.flatMap(Powers::getOptional)
			.flatMap(powers -> powers.getOptionalInstance(power()))
			.flatMap(OptionalUtil.safeCast(Container.class))
			.map(container -> SlotRangeAccess.forContainer(container, range()));
	}

	@Override
	public void validate(ContextValidator validator) {
		SlotRangeProvider.super.validate(validator);
		power().validate(validator.forChild(".power"), InventoryPower.class, () -> power().asDisplayString() + " does not have an inventory!");
		entity().validate(validator.forChild(".entity"));
	}

}
