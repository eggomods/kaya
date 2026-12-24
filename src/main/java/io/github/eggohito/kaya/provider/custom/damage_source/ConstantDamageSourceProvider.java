package io.github.eggohito.kaya.provider.custom.damage_source;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.mixin.access.DamageSourceAccessor;
import io.github.eggohito.kaya.provider.custom.entity.EntityProvider;
import io.github.eggohito.kaya.provider.custom.vec3.Vec3Provider;
import io.github.eggohito.kaya.registry.provider.KayaDamageSourceProviderTypes;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record ConstantDamageSourceProvider(Holder<DamageType> damageType, Optional<EntityProvider> causingEntity, Optional<EntityProvider> directEntity, Optional<Vec3Provider> position) implements DamageSourceProvider {

	public static final MapCodec<ConstantDamageSourceProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		DamageType.CODEC.fieldOf("damage_type").forGetter(ConstantDamageSourceProvider::damageType),
		EntityProvider.CODEC.optionalFieldOf("causing_entity").forGetter(ConstantDamageSourceProvider::causingEntity),
		EntityProvider.CODEC.optionalFieldOf("direct_entity").forGetter(ConstantDamageSourceProvider::directEntity),
		Vec3Provider.CODEC.optionalFieldOf("position").forGetter(ConstantDamageSourceProvider::position)
	).apply(instance, ConstantDamageSourceProvider::new));

	public static final Codec<ConstantDamageSourceProvider> INLINE_CODEC = CODEC.codec();

	public static final StreamCodec<RegistryFriendlyByteBuf, ConstantDamageSourceProvider> STREAM_CODEC = StreamCodec.composite(
		DamageType.STREAM_CODEC, ConstantDamageSourceProvider::damageType,
		ByteBufCodecs.optional(EntityProvider.STREAM_CODEC), ConstantDamageSourceProvider::causingEntity,
		ByteBufCodecs.optional(EntityProvider.STREAM_CODEC), ConstantDamageSourceProvider::directEntity,
		ByteBufCodecs.optional(Vec3Provider.STREAM_CODEC), ConstantDamageSourceProvider::position,
		ConstantDamageSourceProvider::new
	);

	public ConstantDamageSourceProvider(Holder<DamageType> damageType) {
		this(damageType, Optional.empty(), Optional.empty(), Optional.empty());
	}

	public ConstantDamageSourceProvider {

		if (directEntity.isEmpty()) {
			directEntity = causingEntity;
		}

	}

	@Override
	public @NotNull Type<?> getType() {
		return KayaDamageSourceProviderTypes.CONSTANT;
	}

	@Override
	public Optional<DamageSource> getValue(Context context) {
		return Optional.of(this.create(context));
	}

	@Override
	public void validate(ContextValidator validator) {
		DamageSourceProvider.super.validate(validator);
		causingEntity().ifPresent(causingEntity -> causingEntity.validate(validator.forChild(".causing_entity")));
		directEntity().ifPresent(directEntity -> directEntity.validate(validator.forChild(".direct_entity")));
		position().ifPresent(position -> position.validate(validator.forChild(".position")));
	}

	private DamageSource create(Context context) {
		return DamageSourceAccessor.kaya$create(
			damageType(),
			directEntity().flatMap(directEntity -> directEntity.getValue(context.forChild(".direct_entity"))).orElse(null),
			causingEntity().flatMap(causingEntity -> causingEntity.getValue(context.forChild(".causing_entity"))).orElse(null),
			position().flatMap(position -> position.getValue(context.forChild(".position"))).orElse(null)
		);
	}

}
