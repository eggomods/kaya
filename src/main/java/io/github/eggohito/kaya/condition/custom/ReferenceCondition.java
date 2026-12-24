package io.github.eggohito.kaya.condition.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.condition.Condition;
import io.github.eggohito.kaya.condition.manager.ConditionManager;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.registry.KayaConditionTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public record ReferenceCondition(ResourceLocation value) implements Condition {

	public static final MapCodec<ReferenceCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
		.group(ResourceLocation.CODEC.fieldOf("value").forGetter(ReferenceCondition::value))
		.apply(instance, ReferenceCondition::new)
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceCondition> STREAM_CODEC = StreamCodec.composite(
		ResourceLocation.STREAM_CODEC, ReferenceCondition::value,
		ReferenceCondition::new
	);

	@Override
	public Type<?> getType() {
		return KayaConditionTypes.REFERENCE;
	}

	@Override
	public boolean test(Context context) {

		Condition condition = ConditionManager.getInstance()
			.getAsResult(this.value())
			.mapOrElse(Function.identity(), error -> null);

		if (condition == null) {
			return false;
		}

		try {

			if (VISITOR.push(condition)) {
				return condition.test(context.forChild(".{\"" + this.value() + "\"}"));
			}

			else {
				context.forChild(".value").reportProblem("Condition with ID \"" + this.value() + "\" was tested recursively!");
			}

			return false;

		}

		finally {
			VISITOR.pop(condition);
		}

	}

	@Override
	public void validate(ContextValidator validator) {

		Condition.super.validate(validator);
		ContextValidator valueValidator = validator.forChild(".value");

		Condition condition = ConditionManager.getInstance().getAsResult(this.value())
			.resultOrPartial(valueValidator::reportProblem)
			.orElse(null);

		if (condition == null) {
			return;
		}

		try {

			if (VISITOR.push(condition)) {
				condition.validate(validator.forChild(".{\"" + this.value() + "\"}"));
			}

			else {
				valueValidator.reportProblem("Condition with ID \"" + this.value() + "\" was referenced recursively!");
			}

		}

		finally {
			VISITOR.pop(condition);
		}

	}

}
