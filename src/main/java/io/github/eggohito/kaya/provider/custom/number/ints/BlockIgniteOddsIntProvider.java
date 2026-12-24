package io.github.eggohito.kaya.provider.custom.number.ints;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.mixin.access.FireBlockAccessor;
import io.github.eggohito.kaya.provider.custom.block.BlockProvider;
import io.github.eggohito.kaya.provider.custom.number.IntProvider;
import io.github.eggohito.kaya.registry.provider.KayaIntProviderTypes;
import io.github.eggohito.kaya.util.CachedBlock;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record BlockIgniteOddsIntProvider(BlockProvider block) implements IntProvider {

	public static final MapCodec<BlockIgniteOddsIntProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
		.group(BlockProvider.CODEC.fieldOf("block").forGetter(BlockIgniteOddsIntProvider::block))
		.apply(instance, BlockIgniteOddsIntProvider::new)
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, BlockIgniteOddsIntProvider> STREAM_CODEC = StreamCodec.composite(
		BlockProvider.STREAM_CODEC, BlockIgniteOddsIntProvider::block,
		BlockIgniteOddsIntProvider::new
	);

	@Override
	public @NotNull Type<?> getType() {
		return KayaIntProviderTypes.BLOCK_IGNITE_ODDS;
	}

	@Override
	public Optional<Integer> getValue(Context context) {
		return block().getValue(context.forChild(".block"))
			.map(CachedBlock::state)
			.map(state -> ((FireBlockAccessor) Blocks.FIRE).kaya$getIgniteOdds(state));
	}

	@Override
	public void validate(ContextValidator validator) {
		IntProvider.super.validate(validator);
		block().validate(validator.forChild(".block"));
	}

}
