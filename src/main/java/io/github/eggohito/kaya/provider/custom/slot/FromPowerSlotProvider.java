package io.github.eggohito.kaya.provider.custom.slot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.power.PowerIdentifier;
import io.github.eggohito.kaya.power.entity.Powers;
import io.github.eggohito.kaya.provider.custom.entity.EntityProvider;
import io.github.eggohito.kaya.provider.custom.number.IntProvider;
import io.github.eggohito.kaya.registry.provider.KayaSlotProviderTypes;
import io.github.eggohito.kaya.util.MiscUtil;
import io.github.eggohito.kaya.util.OptionalUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.entity.SlotAccess;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record FromPowerSlotProvider(PowerIdentifier power, EntityProvider entity, IntProvider slot) implements SlotProvider {

	public static final MapCodec<FromPowerSlotProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		PowerIdentifier.CODEC.fieldOf("power").forGetter(FromPowerSlotProvider::power),
		EntityProvider.CODEC.fieldOf("entity").forGetter(FromPowerSlotProvider::entity),
		IntProvider.CODEC.fieldOf("slot").forGetter(FromPowerSlotProvider::slot)
	).apply(instance, FromPowerSlotProvider::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, FromPowerSlotProvider> STREAM_CODEC = StreamCodec.composite(
		PowerIdentifier.STREAM_CODEC, FromPowerSlotProvider::power,
		EntityProvider.STREAM_CODEC, FromPowerSlotProvider::entity,
		IntProvider.STREAM_CODEC, FromPowerSlotProvider::slot,
		FromPowerSlotProvider::new
	);

	@Override
	public @NotNull Type<?> getType() {
		return KayaSlotProviderTypes.FROM_POWER;
	}

	@Override
	public Optional<SlotAccess> getValue(Context context) {
		return entity().getValue(context.forChild(".entity"))
			.flatMap(Powers::getOptional)
			.flatMap(powers -> powers.getOptionalInstance(power()))
			.flatMap(OptionalUtil.flatCast(Container.class))
			.flatMap(container -> slot().getValue(context.forChild(".slot"))
				.flatMap(slot -> MiscUtil.createContainerSlotSafely(container, slot)));
	}

	@Override
	public void validate(ContextValidator validator) {
		SlotProvider.super.validate(validator);
		power().validate(validator.forChild(".power"));
		entity().validate(validator.forChild(".entity"));
		slot().validate(validator.forChild(".slot"));
	}

}
