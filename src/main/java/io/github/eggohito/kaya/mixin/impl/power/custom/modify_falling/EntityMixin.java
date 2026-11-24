package io.github.eggohito.kaya.mixin.impl.power.custom.modify_falling;

import io.github.eggohito.kaya.power.custom.ModifyFallingPower;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Entity.class)
public abstract class EntityMixin {

	@ModifyArg(method = "checkFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;fallOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;D)V"))
	double negateFallDamage(double original) {

		try (ModifyFallingPower.VISITOR) {
			return ModifyFallingPower.shouldNegateFallDamage(kaya$thisAsEntity())
				? 0.0
				: original;
		}

	}

	@Unique
	private Entity kaya$thisAsEntity() {
		return (Entity) (Object) this;
	}

}
