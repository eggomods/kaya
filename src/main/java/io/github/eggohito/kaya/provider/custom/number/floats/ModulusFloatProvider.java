package io.github.eggohito.kaya.provider.custom.number.floats;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.custom.number.FloatProvider;
import io.github.eggohito.kaya.registry.provider.KayaFloatProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record ModulusFloatProvider(FloatProvider dividend, FloatProvider divisor) implements FloatProvider {

	public static final MapCodec<ModulusFloatProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		FloatProvider.CODEC.fieldOf("dividend").forGetter(ModulusFloatProvider::dividend),
		FloatProvider.CODEC.fieldOf("divisor").forGetter(ModulusFloatProvider::divisor)
	).apply(instance, ModulusFloatProvider::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ModulusFloatProvider> STREAM_CODEC = StreamCodec.composite(
		FloatProvider.STREAM_CODEC, ModulusFloatProvider::dividend,
		FloatProvider.STREAM_CODEC, ModulusFloatProvider::divisor,
		ModulusFloatProvider::new
	);

	@Override
	public @NotNull Type<?> getType() {
		return KayaFloatProviderTypes.MODULUS;
	}

	@Override
	public Optional<Float> getValue(Context context) {
		return dividend().getValue(context.forChild(".dividend"))
			.flatMap(dividend -> divisor().getValue(context.forChild(".divisor"))
				.filter(divisor -> Math.signum(divisor) != 0.0)
				.map(divisor -> dividend % divisor));
	}

	@Override
	public void validate(ContextValidator validator) {
		FloatProvider.super.validate(validator);
		dividend().validate(validator.forChild(".dividend"));
		divisor().validate(validator.forChild(".divisor"));
	}

}
