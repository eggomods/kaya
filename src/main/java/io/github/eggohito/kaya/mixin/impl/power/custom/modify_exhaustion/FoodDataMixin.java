package io.github.eggohito.kaya.mixin.impl.power.custom.modify_exhaustion;

import io.github.eggohito.kaya.duck.internal.PlayerFoodCache;
import io.github.eggohito.kaya.power.custom.ModifyExhaustionPower;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class FoodDataMixin implements PlayerFoodCache {

	@Unique
	private final ThreadLocal<Player> kaya$owner = new ThreadLocal<>();

	@Override
	public @Nullable Player kaya$getOwner() {
		return this.kaya$owner.get();
	}

	@Override
	public void kaya$setOwner(@Nullable Player player) {

		if (player == null) {
			this.kaya$owner.remove();
		}

		else {
			this.kaya$owner.set(player);
		}

	}

	@Inject(method = "tick", at = @At("HEAD"))
	void cacheOwner(ServerPlayer player, CallbackInfo ci) {
		this.kaya$setOwner(player);
	}

	@Inject(method = "tick", at = @At("TAIL"))
	void clearCache(ServerPlayer player, CallbackInfo ci) {
		this.kaya$setOwner(null);
	}

	@ModifyVariable(method = "addExhaustion", at = @At("HEAD"), argsOnly = true)
	float modifyExhaustion(float original) {
		return ModifyExhaustionPower.modify(this.kaya$getOwner(), original);
	}

}
