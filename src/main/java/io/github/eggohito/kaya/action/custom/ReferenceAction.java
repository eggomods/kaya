package io.github.eggohito.kaya.action.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.action.Action;
import io.github.eggohito.kaya.action.ActionHolder;
import io.github.eggohito.kaya.action.manager.ActionManager;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.registry.KayaActionTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public record ReferenceAction(ResourceLocation value) implements Action {

	public static final MapCodec<ReferenceAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
		.group(ResourceLocation.CODEC.fieldOf("value").forGetter(ReferenceAction::value))
		.apply(instance, ReferenceAction::new)
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceAction> STREAM_CODEC = StreamCodec.composite(
		ResourceLocation.STREAM_CODEC, ReferenceAction::value,
		ReferenceAction::new
	);

	@Override
	public Type<?> getType() {
		return KayaActionTypes.REFERENCE;
	}

	@Override
	public void execute(Context context) {

		ActionHolder<?> holder = ActionManager.getInstance()
			.getAsResult(this.value())
			.mapOrElse(Function.identity(), error -> null);

		if (holder == null) {
			return;
		}

		ResourceLocation id = holder.id();
		Action action = holder.value();

		try {

			if (Action.VISITOR.push(action)) {
				action.execute(context.forChild(".{\"" + id + "\"}"));
			}

			else {
				context.forChild(".value").reportProblem("Action with ID \"" + id + "\" was executed recursively!");
			}

		}

		finally {
			Action.VISITOR.pop(action);
		}

	}

	@Override
	public void validate(ContextValidator validator) {

		Action.super.validate(validator);
		ContextValidator valueValidator = validator.forChild(".value");

		ActionHolder<?> holder = ActionManager.getInstance().getAsResult(this.value())
			.resultOrPartial(valueValidator::reportProblem)
			.orElse(null);

		if (holder == null) {
			return;
		}

		ResourceLocation id = holder.id();
		Action action = holder.value();

		try {

			if (Action.VISITOR.push(action)) {
				action.validate(validator.forChild(".{\"" + id + "\"}"));
			}

			else {
				valueValidator.reportProblem("Action with ID \"" + id + "\" was referenced recursively!");
			}

		}

		finally {
			Action.VISITOR.pop(action);
		}

	}

}
