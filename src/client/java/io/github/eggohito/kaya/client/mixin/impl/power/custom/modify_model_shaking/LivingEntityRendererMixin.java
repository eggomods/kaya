package io.github.eggohito.kaya.client.mixin.impl.power.custom.modify_model_shaking;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.eggohito.kaya.client.util.registry.KayaSharedStateDataKeys;
import io.github.eggohito.kaya.power.custom.ModifyModelShakingPower;
import io.github.eggohito.kaya.power.entity.Powers;
import io.github.eggohito.kaya.util.BooleanSuppliers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState> {

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("HEAD"))
	void extractProxyShakingState(T entity, S renderState, float partialTick, CallbackInfo ci) {
		renderState.kaya$setData(KayaSharedStateDataKeys.LET_EM_SHAKE, () -> Powers.hasInstances(entity, ModifyModelShakingPower.Instance.class, instance -> instance.isActive(entity)));
	}

	@ModifyReturnValue(method = "isShaking", at = @At("RETURN"))
	boolean letEntitiesShake(boolean original, S renderState) {

		try {
			return original
				|| renderState.kaya$getDataOrElse(KayaSharedStateDataKeys.LET_EM_SHAKE, BooleanSuppliers.ALWAYS_FALSE).getAsBoolean();
		}

		finally {
			renderState.kaya$setData(KayaSharedStateDataKeys.LET_EM_SHAKE, null);
		}

	}

}
