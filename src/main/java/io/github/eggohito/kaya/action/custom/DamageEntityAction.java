package io.github.eggohito.kaya.action.custom;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.action.Action;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.provider.custom.damage_source.ConstantDamageSourceProvider;
import io.github.eggohito.kaya.provider.custom.damage_source.DamageSourceProvider;
import io.github.eggohito.kaya.provider.custom.entity.EntityProvider;
import io.github.eggohito.kaya.provider.custom.number.FloatProvider;
import io.github.eggohito.kaya.registry.KayaActionTypes;
import io.github.eggohito.kaya.util.MapCodecUtil;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageType;

import java.util.Optional;
import java.util.stream.Stream;

public record DamageEntityAction(DamageSourceProvider source, FloatProvider amount, EntityProvider victim) implements Action {

	private static final MapCodec<DamageEntityAction> DIRECT_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		DamageSourceProvider.CODEC.fieldOf("source").forGetter(DamageEntityAction::source),
		FloatProvider.CODEC.fieldOf("amount").forGetter(DamageEntityAction::amount),
		EntityProvider.CODEC.fieldOf("victim").forGetter(DamageEntityAction::victim)
	).apply(instance, DamageEntityAction::new));

	@Deprecated(forRemoval = true)
	private static final MapCodec<DamageEntityAction> LEGACY_CODEC = new MapCodec<>() {

		@Override
		public <T> Stream<T> keys(DynamicOps<T> ops) {
			return Legacy.CODEC.keys(ops);
		}

		@Override
		public <T> DataResult<DamageEntityAction> decode(DynamicOps<T> ops, MapLike<T> input) {
			return Legacy.CODEC.decode(ops, input).map(Legacy::update);
		}

		@Override
		public <T> RecordBuilder<T> encode(DamageEntityAction input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
			//  should be fine. it's not like this codec is going to be used aside from decoding :clueless:
			return DIRECT_CODEC.encode(input, ops, prefix);
		}

		private record Legacy(Holder<DamageType> damageType, FloatProvider amount, EntityProvider victim, Optional<EntityProvider> attacker) {

			private static final MapCodec<Legacy> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				DamageType.CODEC.fieldOf("damage_type").forGetter(Legacy::damageType),
				FloatProvider.CODEC.fieldOf("amount").forGetter(Legacy::amount),
				EntityProvider.CODEC.fieldOf("victim").forGetter(Legacy::victim),
				EntityProvider.CODEC.optionalFieldOf("attacker").forGetter(Legacy::attacker)
			).apply(instance, Legacy::new));

			private DamageEntityAction update() {
				return new DamageEntityAction(damageType(), amount(), victim(), attacker());
			}

		}

	};

	public static final MapCodec<DamageEntityAction> CODEC = MapCodecUtil.withAlternative(DIRECT_CODEC, LEGACY_CODEC);

	public static final StreamCodec<RegistryFriendlyByteBuf, DamageEntityAction> STREAM_CODEC = StreamCodec.composite(
		DamageSourceProvider.STREAM_CODEC, DamageEntityAction::source,
		FloatProvider.STREAM_CODEC, DamageEntityAction::amount,
		EntityProvider.STREAM_CODEC, DamageEntityAction::victim,
		DamageEntityAction::new
	);

	@Deprecated(forRemoval = true)
	public DamageEntityAction(Holder<DamageType> damageType, FloatProvider amount, EntityProvider victim, Optional<EntityProvider> attacker) {
		this(new ConstantDamageSourceProvider(damageType, attacker, attacker, Optional.empty()), amount, victim);
	}

	@Override
	public Type<?> getType() {
		return KayaActionTypes.DAMAGE_ENTITY;
	}

	@Override
	public void execute(Context context) {

		if (!(context.level() instanceof ServerLevel serverLevel)) {
			return;
		}

		victim().getValue(context.forChild(".victim"))
			.ifPresent(victim -> amount().getValue(context.forChild(".amount"))
				.ifPresent(amount -> source().getValue(context.forChild(".source"))
					.ifPresent(source -> victim.hurtServer(serverLevel, source, amount))));

	}

	@Override
	public void validate(ContextValidator validator) {
		Action.super.validate(validator);
		amount().validate(validator.forChild(".amount"));
		victim().validate(validator.forChild(".victim"));
	}

}
