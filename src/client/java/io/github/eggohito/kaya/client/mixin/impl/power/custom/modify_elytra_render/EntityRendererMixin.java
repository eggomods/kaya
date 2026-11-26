package io.github.eggohito.kaya.client.mixin.impl.power.custom.modify_elytra_render;

import io.github.eggohito.kaya.client.util.registry.KayaSharedStateDataKeys;
import io.github.eggohito.kaya.power.custom.ModifyElytraRenderPower;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {

	@Inject(method = "extractRenderState", at = @At("HEAD"))
	void extractHasPowerElytraRendererState(T entity, S renderState, float partialTick, CallbackInfo ci) {
		renderState.kaya$setData(KayaSharedStateDataKeys.POWER_ELYTRA_RENDER_TASK, ModifyElytraRenderPower.RenderTask.createNullable(entity));
	}

}
