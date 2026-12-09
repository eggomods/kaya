package io.github.eggohito.kaya.mixin.impl.event.registry_freeze_callback;

import io.github.eggohito.kaya.event.RegistryFreezeCallback;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin<T> {

	@Shadow
	@Final
	private ResourceKey<? extends Registry<T>> key;

	@Inject(method = "freeze", at = @At("RETURN"), slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/core/MappedRegistry;frozen:Z", opcode = Opcodes.PUTFIELD)))
	void onRegistryFrozen(CallbackInfoReturnable<Registry<T>> cir) {
		RegistryFreezeCallback.EVENT.invoker().onFrozen(this.key);
	}

}
