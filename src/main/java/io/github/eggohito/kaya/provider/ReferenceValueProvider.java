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

import java.util.Optional;
import java.util.function.Function;

public interface ReferenceValueProvider<V, P extends ValueProvider<V>> extends ValueProvider<V> {

	ValueProvider.Kind<P> targetKind();

	ResourceKey<? extends Registry<P>> registryKey();

	ResourceLocation value();

	@Override
	default Optional<V> getValue(Context context) {
		ValueProviderManager<P> manager = ValueProviderManager.getInstance(this.targetKind());
		return manager.getAsResult(this.value()).mapOrElse(
			provider -> {

				try {

					if (context.visitor().push(provider)) {
						return provider.getValue(context.forChild(".{\"" + this.value() + "\"}"));
					}

					else {
						context.forChild(".value").reportProblem("%s provider with ID \"%s\" was queried recursively!".formatted(StringUtils.capitalize(manager.kindType()), this.value()));
					}

				}

				finally {
					context.visitor().pop(provider);
				}

				return Optional.empty();

			},
			error -> Optional.empty()
		);
	}

	@Override
	default void validate(ContextValidator validator) {

		ValueProviderManager<P> manager = ValueProviderManager.getInstance(this.targetKind());
		ValueProvider.super.validate(validator);

		ResourceKey<P> valueKey = ResourceKey.create(this.registryKey(), this.value());
		ContextValidator valueValidator = validator.forChild(".value");

		if (valueValidator.hasVisited(valueKey)) {
			valueValidator.reportProblem("%s provider with ID \"%s\" was referenced recursively!".formatted(StringUtils.capitalize(manager.kindType()), this.value()));
		}

		else {
			manager.getAsResult(this.value())
				.ifSuccess(provider -> provider.validate(validator.visitChild(".{\"" + valueKey.location() + "\"}", valueKey)))
				.ifError(error -> valueValidator.reportProblem(error.message()));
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
