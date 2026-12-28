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
import io.github.eggohito.kaya.provider.custom.item.ItemProvider;
import io.github.eggohito.kaya.provider.custom.slot_range.SlotRangeProvider;
import io.github.eggohito.kaya.registry.KayaActionTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public record ReplaceItemsAction(SlotRangeProvider slotRange, ItemProvider replacement, Condition replacingCondition, Action onReplacedAction) implements Action {

	public static final ItemContextParameter REPLACING_ITEM = new ItemContextParameter(Kaya.id("replacing_item"));
	public static final SlotContextParameter REPLACING_ITEM_SLOT = new SlotContextParameter(REPLACING_ITEM.name().withSuffix("/slot"));

	public static final ContextValidator.Parameters PARAMETERS = new ContextValidator.Parameters.Builder()
		.required(REPLACING_ITEM)
		.required(REPLACING_ITEM_SLOT)
		.build();

	public static final MapCodec<ReplaceItemsAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		SlotRangeProvider.CODEC.fieldOf("slot_range").forGetter(ReplaceItemsAction::slotRange),
		ItemProvider.CODEC.fieldOf("replacement").forGetter(ReplaceItemsAction::replacement),
		Condition.CODEC.optionalFieldOf("replacing_condition", new ConstantCondition(true)).forGetter(ReplaceItemsAction::replacingCondition),
		Action.CODEC.optionalFieldOf("on_replaced_action", NothingAction.INSTANCE).forGetter(ReplaceItemsAction::onReplacedAction)
	).apply(instance, ReplaceItemsAction::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ReplaceItemsAction> STREAM_CODEC = StreamCodec.composite(
		SlotRangeProvider.STREAM_CODEC, ReplaceItemsAction::slotRange,
		ItemProvider.STREAM_CODEC, ReplaceItemsAction::replacement,
		Condition.STREAM_CODEC, ReplaceItemsAction::replacingCondition,
		Action.STREAM_CODEC, ReplaceItemsAction::onReplacedAction,
		ReplaceItemsAction::new
	);

	@Override
	public Type<?> getType() {
		return KayaActionTypes.REPLACE_ITEMS;
	}

	@Override
	public void execute(Context context) {

		for (var slot : slotRange().getSlots(context.forChild(".slot_range"))) {

			Context replacingContext = new Context.Builder(context)
				.withRequired(REPLACING_ITEM, slot.get())
				.withRequired(REPLACING_ITEM_SLOT, slot)
				.build(context.level());

			if (!replacingCondition().test(replacingContext.forChild(".replacing_condition"))) {
				continue;
			}

			Optional<ItemStack> replacement = replacement()
				.getValue(replacingContext.forChild(".replacement"))
				.map(ItemStack::copy);

			if (replacement.isEmpty()) {
				continue;
			}

			slot.set(replacement.get());
			onReplacedAction().execute(replacingContext.forChild(".on_replaced_action"));

		}

	}

	@Override
	public void validate(ContextValidator validator) {

		Action.super.validate(validator);
		ContextValidator replacingValidator = validator.withParams(PARAMETERS);

		slotRange().validate(validator.forChild(".slot_range"));
	    replacement().validate(validator.forChild(".replacement"));
		replacingCondition().validate(replacingValidator.forChild(".replacing_condition"));
		onReplacedAction().validate(replacingValidator.forChild(".on_replaced_action"));

	}

}
