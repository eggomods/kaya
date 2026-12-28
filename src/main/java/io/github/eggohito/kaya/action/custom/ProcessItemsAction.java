package io.github.eggohito.kaya.action.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.action.Action;
import io.github.eggohito.kaya.condition.Condition;
import io.github.eggohito.kaya.condition.custom.ConstantCondition;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.context.parameter.ItemContextParameter;
import io.github.eggohito.kaya.context.parameter.SlotContextParameter;
import io.github.eggohito.kaya.provider.custom.number.IntProvider;
import io.github.eggohito.kaya.provider.custom.slot_range.SlotRangeProvider;
import io.github.eggohito.kaya.provider.custom.vec3.Vec3Provider;
import io.github.eggohito.kaya.registry.KayaActionTypes;
import io.github.eggohito.kaya.util.CachedBlock;
import io.github.eggohito.kaya.util.ItemUtil;
import io.github.eggohito.kaya.util.SlotProcessMode;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record ProcessItemsAction(SlotRangeProvider slotRange, SlotProcessMode processMode, Condition processingCondition, Action onProcessedAction, Optional<Vec3Provider> position, Optional<IntProvider> limit) implements Action {

	public static final ItemContextParameter PROCESSING_ITEM = new ItemContextParameter(Kaya.id("processing_item"));
	public static final SlotContextParameter PROCESSING_ITEM_SLOT = new SlotContextParameter(PROCESSING_ITEM.name().withSuffix("/slot"));

	public static final ContextValidator.Parameters PARAMETERS = new ContextValidator.Parameters.Builder()
		.required(PROCESSING_ITEM)
		.required(PROCESSING_ITEM_SLOT)
		.build();

	public static final MapCodec<ProcessItemsAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		SlotRangeProvider.CODEC.fieldOf("slot_range").forGetter(ProcessItemsAction::slotRange),
		SlotProcessMode.CODEC.fieldOf("process_mode").forGetter(ProcessItemsAction::processMode),
		Condition.CODEC.optionalFieldOf("processing_condition", new ConstantCondition(true)).forGetter(ProcessItemsAction::processingCondition),
		Action.CODEC.fieldOf("on_processed_action").forGetter(ProcessItemsAction::onProcessedAction),
		Vec3Provider.CODEC.optionalFieldOf("position").forGetter(ProcessItemsAction::position),
		IntProvider.CODEC.optionalFieldOf("limit").forGetter(ProcessItemsAction::limit)
	).apply(instance, ProcessItemsAction::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ProcessItemsAction> STREAM_CODEC = StreamCodec.composite(
		SlotRangeProvider.STREAM_CODEC, ProcessItemsAction::slotRange,
		SlotProcessMode.STREAM_CODEC, ProcessItemsAction::processMode,
		Condition.STREAM_CODEC, ProcessItemsAction::processingCondition,
		Action.STREAM_CODEC, ProcessItemsAction::onProcessedAction,
		ByteBufCodecs.optional(Vec3Provider.STREAM_CODEC), ProcessItemsAction::position,
		ByteBufCodecs.optional(IntProvider.STREAM_CODEC), ProcessItemsAction::limit,
		ProcessItemsAction::new
	);

	@Override
	public Type<?> getType() {
		return KayaActionTypes.PROCESS_ITEMS;
	}

	@Override
	public void execute(Context context) {

		if (!(context.level() instanceof ServerLevel serverLevel)) {
			return;
		}

		int totalProcessed = 0;
		int limit = 0;

		if (limit().isPresent()) {

			Optional<Integer> definedLimit = limit()
				.orElseThrow()
				.getValue(context.forChild(".limit"));

			if (definedLimit.isEmpty()) {
				return;
			}

			limit = definedLimit.orElseThrow();

		}

		for (var slot : slotRange().getSlots(context.forChild(".slot_range"))) {

			if (slot.get().isEmpty()) {
				continue;
			}

			switch (processMode()) {
				case ITEMS -> {

					int count = limit > 0
						? Math.min(limit, slot.get().getCount())
						: slot.get().getCount();

					for (int i = 0; i < count; i++) {

						SlotAccess slotCopy = ItemUtil.createSlot(slot.get().copyWithCount(1));
						Context processingContext = new Context.Builder(context)
							.withRequired(PROCESSING_ITEM, slotCopy.get())
							.withRequired(PROCESSING_ITEM_SLOT, slotCopy)
							.build(context.level());

						if (!processingCondition().test(processingContext.forChild(".processing_condition"))) {
							continue;
						}

						onProcessedAction().execute(processingContext.forChild(".on_processed_action"));

						if (!ItemStack.isSameItemSameComponents(slot.get(), slotCopy.get())) {

							Vec3 position = position()
								.flatMap(self -> self.getValue(processingContext.forChild(".position")))
								.filter(pos -> CachedBlock.validate(serverLevel, BlockPos.containing(pos)))
								.orElse(null);

							if (position == null || !ItemUtil.plop(serverLevel, position, slotCopy.get(), ItemEntity::setNoPickUpDelay)) {
								continue;
							}

							slot.get().shrink(1);

						}

						totalProcessed++;

						if (limit > 0 && totalProcessed >= limit) {
							return;
						}

					}

				}
				case STACKS -> {

					Context processingContext = new Context.Builder(context)
						.withRequired(PROCESSING_ITEM, slot.get())
						.withRequired(PROCESSING_ITEM_SLOT, slot)
						.build(context.level());

					if (!processingCondition().test(processingContext.forChild(".processing_condition"))) {
						continue;
					}

					onProcessedAction().execute(processingContext.forChild(".on_processed_action"));
					totalProcessed++;

					if (limit > 0 && totalProcessed >= limit) {
						return;
					}

				}
			}

		}

	}

	@Override
	public void validate(ContextValidator validator) {

		Action.super.validate(validator);
		ContextValidator modifyingValidator = validator.withParams(PARAMETERS);

		slotRange().validate(validator.forChild(".slot_range"));
		processingCondition().validate(modifyingValidator.forChild(".processing_condition"));
		onProcessedAction().validate(modifyingValidator.forChild(".on_processed_action"));
		position().ifPresent(position -> position.validate(modifyingValidator.forChild(".position")));
		limit().ifPresent(limit -> limit.validate(validator.forChild(".limit")));

	}

}
