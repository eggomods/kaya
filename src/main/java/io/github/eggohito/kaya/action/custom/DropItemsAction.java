package io.github.eggohito.kaya.action.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.action.Action;
import io.github.eggohito.kaya.condition.Condition;
import io.github.eggohito.kaya.condition.custom.ConstantCondition;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.context.parameter.EntityContextParameter;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record DropItemsAction(SlotRangeProvider slotRange, SlotProcessMode processMode, Condition droppingCondition, Action onDroppedAction, Vec3Provider position, Optional<IntProvider> pickupDelay, Optional<IntProvider> limit) implements Action {

	public static final ItemContextParameter DROPPING_ITEM = new ItemContextParameter(Kaya.id("dropping_item"));
	public static final SlotContextParameter DROPPING_ITEM_SLOT = new SlotContextParameter(DROPPING_ITEM.name().withSuffix("/slot"));
	public static final EntityContextParameter DROPPING_ITEM_ENTITY = new EntityContextParameter(DROPPING_ITEM.name().withSuffix("/entity"));

	private static final ContextValidator.Parameters.Builder PARAMETERS = new ContextValidator.Parameters.Builder()
		.required(DROPPING_ITEM)
		.required(DROPPING_ITEM_SLOT);

	public static final ContextValidator.Parameters DROPPING_PARAMETERS = PARAMETERS.build();
	public static final ContextValidator.Parameters DROPPED_PARAMETERS = PARAMETERS.required(DROPPING_ITEM_ENTITY).build();

	public static final MapCodec<DropItemsAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		SlotRangeProvider.CODEC.fieldOf("slot_range").forGetter(DropItemsAction::slotRange),
		SlotProcessMode.CODEC.fieldOf("process_mode").forGetter(DropItemsAction::processMode),
		Condition.CODEC.optionalFieldOf("dropping_condition", new ConstantCondition(true)).forGetter(DropItemsAction::droppingCondition),
		Action.CODEC.optionalFieldOf("on_dropped_action", NothingAction.INSTANCE).forGetter(DropItemsAction::onDroppedAction),
		Vec3Provider.CODEC.fieldOf("position").forGetter(DropItemsAction::position),
		IntProvider.CODEC.optionalFieldOf("pickup_delay").forGetter(DropItemsAction::pickupDelay),
		IntProvider.CODEC.optionalFieldOf("limit").forGetter(DropItemsAction::limit)
	).apply(instance, DropItemsAction::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, DropItemsAction> STREAM_CODEC = StreamCodec.composite(
		SlotRangeProvider.STREAM_CODEC, DropItemsAction::slotRange,
		SlotProcessMode.STREAM_CODEC, DropItemsAction::processMode,
		Condition.STREAM_CODEC, DropItemsAction::droppingCondition,
		Action.STREAM_CODEC, DropItemsAction::onDroppedAction,
		Vec3Provider.STREAM_CODEC, DropItemsAction::position,
		ByteBufCodecs.optional(IntProvider.STREAM_CODEC), DropItemsAction::pickupDelay,
		ByteBufCodecs.optional(IntProvider.STREAM_CODEC), DropItemsAction::limit,
		DropItemsAction::new
	);

	@Override
	public Type<?> getType() {
		return KayaActionTypes.DROP_ITEMS;
	}

	@Override
	public void execute(Context context) {

		if (!(context.level() instanceof ServerLevel serverLevel)) {
			return;
		}

		int totalDropped = 0;
		int limit = 0;

		if (limit().isPresent()) {

			Optional<Integer> definedLimit = limit()
				.orElseThrow()
				.getValue(context.forChild(".limit"));

			if (definedLimit.isEmpty()) {
				return;
			}

			limit = definedLimit.get();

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

						SlotAccess droppingSlot = ItemUtil.createSlot(slot.get().copyWithCount(1));
						Context droppingContext = new Context.Builder(context)
							.withRequired(DROPPING_ITEM, droppingSlot.get())
							.withRequired(DROPPING_ITEM_SLOT, droppingSlot)
							.build(serverLevel);

						if (!droppingCondition().test(droppingContext.forChild(".dropping_condition")) || !this.plop(serverLevel, droppingContext, droppingSlot)) {
							continue;
						}

						slot.get().shrink(1);
						totalDropped++;

						if (limit > 0 && totalDropped >= limit) {
							return;
						}

					}

				}
				case STACKS -> {

					Context droppingContext = new Context.Builder(context)
						.withRequired(DROPPING_ITEM, slot.get())
						.withRequired(DROPPING_ITEM_SLOT, slot)
						.build(serverLevel);

					if (droppingCondition().test(droppingContext.forChild(".dropping_condition")) && this.plop(serverLevel, droppingContext, ItemUtil.createSlot(slot.get().copyAndClear()))) {
						totalDropped++;
					}

					if (limit > 0 && totalDropped >= limit) {
						return;
					}

				}
			}

		}

	}

	@Override
	public void validate(ContextValidator validator) {

		Action.super.validate(validator);

		ContextValidator droppingValidator = validator.withParams(DROPPING_PARAMETERS);
		ContextValidator droppedValidator = validator.withParams(DROPPED_PARAMETERS);

		slotRange().validate(validator.forChild(".slot_range"));
		droppingCondition().validate(droppingValidator.forChild(".dropping_condition"));
		onDroppedAction().validate(droppedValidator.forChild(".on_dropped_action"));
		position().validate(droppingValidator.forChild(".position"));
		pickupDelay().ifPresent(pickupDelay -> pickupDelay.validate(droppedValidator.forChild(".pickup_delay")));
		limit().ifPresent(limit -> limit.validate(validator.forChild(".limit")));

	}

	private boolean plop(ServerLevel level, Context context, SlotAccess slot) {

		Vec3 position = position().getValue(context.forChild(".position"))
			.filter(self -> CachedBlock.validate(level, BlockPos.containing(self)))
			.orElse(null);

		if (position == null) {
			return false;
		}

		ItemEntity itemEntity = new ItemEntity(EntityType.ITEM, level);

		itemEntity.setItem(slot.get());
		itemEntity.setPos(position);

		ItemUtil.randomMotion(level.getRandom(), itemEntity);

		if (!level.addFreshEntity(itemEntity)) {
			return false;
		}

		Context droppedContext = new Context.Builder(context)
			.withRequired(DROPPING_ITEM, slot.get())
			.withRequired(DROPPING_ITEM_SLOT, slot)
			.withRequired(DROPPING_ITEM_ENTITY, itemEntity)
			.build(level);

		pickupDelay()
			.flatMap(self -> self.getValue(droppedContext.forChild(".pickup_delay")))
			.ifPresentOrElse(itemEntity::setPickUpDelay, itemEntity::setDefaultPickUpDelay);

		onDroppedAction().execute(droppedContext.forChild(".on_dropped_action"));
		return true;

	}

}
