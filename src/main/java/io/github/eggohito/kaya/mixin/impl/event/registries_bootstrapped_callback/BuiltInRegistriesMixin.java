package io.github.eggohito.kaya.mixin.impl.event.registries_bootstrapped_callback;

import io.github.eggohito.kaya.event.RegistriesFrozenCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BuiltInRegistries.class)
public abstract class BuiltInRegistriesMixin {

	@Inject(method = "freeze", at = @At("TAIL"))
	private static void onFrozen(CallbackInfo ci) {
		RegistriesFrozenCallback.EVENT.invoker().onFrozen();
	}

}
