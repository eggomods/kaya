package io.github.eggohito.kaya.mixin.impl.power.custom.modify_exhaustion;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.eggohito.kaya.duck.internal.PlayerFoodCache;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class PlayerMixin {

	@WrapOperation(method = "causeFoodExhaustion", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;addExhaustion(F)V"))
	void cacheAndClear(FoodData foodData, float exhaustion, Operation<Void> original) {

		PlayerFoodCache foodCache = (PlayerFoodCache) foodData;
		foodCache.kaya$setOwner((Player) (Object) this);

		original.call(foodData, exhaustion);
		foodCache.kaya$setOwner(null);

	}

}
