package io.github.eggohito.kaya.provider.custom.number.ints;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.custom.number.IntProvider;
import io.github.eggohito.kaya.registry.provider.KayaIntProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record ModulusIntProvider(IntProvider dividend, IntProvider divisor) implements IntProvider {

	public static final MapCodec<ModulusIntProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		IntProvider.CODEC.fieldOf("dividend").forGetter(ModulusIntProvider::dividend),
		IntProvider.CODEC.fieldOf("divisor").forGetter(ModulusIntProvider::divisor)
	).apply(instance, ModulusIntProvider::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ModulusIntProvider> STREAM_CODEC = StreamCodec.composite(
		IntProvider.STREAM_CODEC, ModulusIntProvider::dividend,
		IntProvider.STREAM_CODEC, ModulusIntProvider::divisor,
		ModulusIntProvider::new
	);

	@Override
	public @NotNull Type<?> getType() {
		return KayaIntProviderTypes.MODULUS;
	}

	@Override
	public Optional<Integer> getValue(Context context) {
		return dividend().getValue(context.forChild(".dividend"))
			.flatMap(dividend -> divisor().getValue(context.forChild(".divisor"))
				.filter(divisor -> divisor != 0)
				.map(divisor -> dividend % divisor));
	}

	@Override
	public void validate(ContextValidator validator) {
		IntProvider.super.validate(validator);
		dividend().validate(validator.forChild(".dividend"));
		divisor().validate(validator.forChild(".divisor"));
	}

}
