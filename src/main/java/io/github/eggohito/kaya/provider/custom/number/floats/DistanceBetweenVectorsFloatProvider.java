package io.github.eggohito.kaya.provider.custom.number.floats;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.custom.number.FloatProvider;
import io.github.eggohito.kaya.provider.custom.vec3.Vec3Provider;
import io.github.eggohito.kaya.registry.provider.KayaFloatProviderTypes;
import io.github.eggohito.kaya.util.Shape;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record DistanceBetweenVectorsFloatProvider(Shape shape, Vec3Provider first, Vec3Provider second) implements FloatProvider {

	public static final MapCodec<DistanceBetweenVectorsFloatProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Shape.CODEC.optionalFieldOf("shape", Shape.SPHERE).forGetter(DistanceBetweenVectorsFloatProvider::shape),
		Vec3Provider.CODEC.fieldOf("first").forGetter(DistanceBetweenVectorsFloatProvider::first),
		Vec3Provider.CODEC.fieldOf("second").forGetter(DistanceBetweenVectorsFloatProvider::second)
	).apply(instance, DistanceBetweenVectorsFloatProvider::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, DistanceBetweenVectorsFloatProvider> STREAM_CODEC = StreamCodec.composite(
		Shape.STREAM_CODEC, DistanceBetweenVectorsFloatProvider::shape,
		Vec3Provider.STREAM_CODEC, DistanceBetweenVectorsFloatProvider::first,
		Vec3Provider.STREAM_CODEC, DistanceBetweenVectorsFloatProvider::second,
		DistanceBetweenVectorsFloatProvider::new
	);

	@Override
	public @NotNull FloatProvider.Type<?> getType() {
		return KayaFloatProviderTypes.DISTANCE_BETWEEN_VECTORS;
	}

	@Override
	public Optional<Float> getValue(Context context) {
		return first().getValue(context.forChild(".first"))
			.flatMap(first -> second().getValue(context.forChild(".second"))
				.map(second -> (float) shape().getDistance(first, second)));
	}

	@Override
	public void validate(ContextValidator validator) {
		FloatProvider.super.validate(validator);
		first().validate(validator.forChild(".first"));
		second().validate(validator.forChild(".second"));
	}

}
