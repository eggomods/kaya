package io.github.eggohito.kaya.mixin.access;

import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FireBlock.class)
public interface FireBlockAccessor {

	@Invoker("getBurnOdds")
	int kaya$getBurnOdds(BlockState state);

	@Invoker("getIgniteOdds")
	int kaya$getIgniteOdds(BlockState state);

}
