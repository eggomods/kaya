package io.github.eggohito.kaya.provider;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.context.ContextValidator;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;
import java.util.function.BiFunction;

public interface ProvideContextValueProvider<V, P extends ValueProvider<V>> extends ValueProvider<V> {

	P value();

	ContextParameterMap parameters();

	@Override
	default Optional<V> getValue(Context context) {
		return value().getValue(parameters()
			.forUser(context, ctx -> ctx.forChild(".parameters"))
			.forChild(".value")
		);
	}

	@Override
	default void validate(ContextValidator validator) {
		ValueProvider.super.validate(validator);
		value().validate(validator.withParams(parameters().forValidation()).forChild(".value"));
		parameters().validate(validator.forChild(".parameters"));
	}

	static <P extends ValueProvider<?>, M extends ProvideContextValueProvider<?, P>> MapCodec<M> mapCodec(Codec<P> providerCodec, BiFunction<P, ContextParameterMap, M> constructor) {
		return RecordCodecBuilder.mapCodec(instance -> instance.group(
			providerCodec.fieldOf("value").forGetter(ProvideContextValueProvider::value),
			ContextParameterMap.CODEC.fieldOf("parameters").forGetter(ProvideContextValueProvider::parameters)
		).apply(instance, constructor));
	}

	static <P extends ValueProvider<?>, M extends ProvideContextValueProvider<?, P>> StreamCodec<RegistryFriendlyByteBuf, M> streamCodec(StreamCodec<RegistryFriendlyByteBuf, P> providerCodec, BiFunction<P, ContextParameterMap, M> constructor) {
		return StreamCodec.composite(
			providerCodec, ProvideContextValueProvider::value,
			ContextParameterMap.STREAM_CODEC, ProvideContextValueProvider::parameters,
			constructor
		);
	}

}
