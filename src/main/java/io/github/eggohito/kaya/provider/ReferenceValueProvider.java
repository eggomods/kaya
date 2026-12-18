package io.github.eggohito.kaya.provider;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.manager.ValueProviderManager;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Function;

public interface ReferenceValueProvider<V, P extends ValueProvider<V>> extends ValueProvider<V> {

	@NotNull
	ValueProvider.Kind<P> referencedKind();

	@NotNull
	ResourceKey<? extends Registry<P>> referencedRegistryKey();

	ResourceLocation value();

	@Override
	default Optional<V> getValue(Context context) {

		ValueProviderManager<P> manager = ValueProviderManager.getInstance(this.referencedKind());
		P provider = manager.getAsResult(this.value()).mapOrElse(Function.identity(), error -> null);

		if (provider == null) {
			return Optional.empty();
		}

		try {

			if (VISITOR.push(provider)) {
				return provider.getValue(context.forChild(".{\"" + this.value() + "\"}"));
			}

			else {
				context.forChild(".value").reportProblem(StringUtils.capitalize(manager.kindType()) + " provider with ID \"" + this.value() + "\" was queried recursively!");
			}

			return Optional.empty();

		}

		finally {
			VISITOR.pop(provider);
		}

	}

	@Override
	default void validate(ContextValidator validator) {

		ValueProviderManager<P> manager = ValueProviderManager.getInstance(this.referencedKind());
		ContextValidator valueValidator = validator.forChild(".value");

		P provider = manager.getAsResult(this.value())
			.resultOrPartial(valueValidator::reportProblem)
			.orElse(null);

		if (provider == null) {
			return;
		}

		try {

			if (VISITOR.push(provider)) {
				provider.validate(validator.forChild(".{\"" + this.value() + "\"}"));
			}

			else {
				valueValidator.reportProblem(StringUtils.capitalize(manager.kindType()) + " provider with ID \"" + this.value() + "\" was referenced recursively!");
			}

		}

		finally {
			VISITOR.pop(provider);
		}

	}

	static <P extends ValueProvider<?>, M extends ReferenceValueProvider<?, P>> MapCodec<M> mapCodec(Function<ResourceLocation, M> constructor) {
		return RecordCodecBuilder.mapCodec(instance -> instance
			.group(ResourceLocation.CODEC.fieldOf("value").forGetter(ReferenceValueProvider::value))
			.apply(instance, constructor)
		);
	}

	static <P extends ValueProvider<?>, M extends ReferenceValueProvider<?, P>> StreamCodec<RegistryFriendlyByteBuf, M> streamCodec(Function<ResourceLocation, M> constructor) {
		return StreamCodec.composite(
			ResourceLocation.STREAM_CODEC, ReferenceValueProvider::value,
			constructor
		);
	}

}
