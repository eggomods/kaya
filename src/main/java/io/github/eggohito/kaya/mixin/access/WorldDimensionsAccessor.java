package io.github.eggohito.kaya.mixin.access;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(WorldDimensions.class)
public interface WorldDimensionsAccessor {

	@Accessor("BUILTIN_ORDER")
	static Set<ResourceKey<LevelStem>> kaya$getBuiltinOrder() {
		throw new UnsupportedOperationException();
	}

}
