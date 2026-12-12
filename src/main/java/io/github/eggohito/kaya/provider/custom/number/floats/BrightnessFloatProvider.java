package io.github.eggohito.kaya.provider.custom.number.floats;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.codec.KayaCodecs;
import io.github.eggohito.kaya.codec.KayaStreamCodecs;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.custom.number.FloatProvider;
import io.github.eggohito.kaya.provider.custom.vec3.Vec3Provider;
import io.github.eggohito.kaya.registry.provider.KayaFloatProviderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record BrightnessFloatProvider(Optional<LightLayer> lightType, Vec3Provider position) implements FloatProvider {

	public static final MapCodec<BrightnessFloatProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		KayaCodecs.LIGHT_TYPE.optionalFieldOf("light_type").forGetter(BrightnessFloatProvider::lightType),
		Vec3Provider.CODEC.fieldOf("position").forGetter(BrightnessFloatProvider::position)
	).apply(instance, BrightnessFloatProvider::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, BrightnessFloatProvider> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.optional(KayaStreamCodecs.LIGHT_TYPE), BrightnessFloatProvider::lightType,
		Vec3Provider.STREAM_CODEC, BrightnessFloatProvider::position,
		BrightnessFloatProvider::new
	);

	@Override
	public @NotNull FloatProvider.Type<?> getType() {
		return KayaFloatProviderTypes.BRIGHTNESS;
	}

	@SuppressWarnings("deprecation")
	@Override
	public Optional<Float> getValue(Context context) {
		Level level = context.level();
		return position().getValue(context.forChild(".position"))
			.map(BlockPos::containing)
			.map(position -> lightType()
				.map(lightType -> getBrightness(level, lightType, position))
				.orElseGet(() -> level.getLightLevelDependentMagicValue(position)));
	}

	@Override
	public void validate(ContextValidator validator) {
		FloatProvider.super.validate(validator);
		position().validate(validator.forChild(".position"));
	}

	private static float getBrightness(Level level, LightLayer layer, BlockPos pos) {

		float percent = getAmbientLight(level, layer, pos) / 15.0F;
		float start = percent / (4.0F - 3.0F * percent);

		return Mth.lerp(level.dimensionType().ambientLight(), start, 1.0F);

	}

	private static int getAmbientLight(Level level, LightLayer layer, BlockPos pos) {

		int lightLevel = level.getBrightness(layer, pos);

		if (layer == LightLayer.SKY) {
			lightLevel -= level.getSkyDarken(); //  apply ambient darkness to the current skylight level
		}

		return lightLevel;

	}

}
