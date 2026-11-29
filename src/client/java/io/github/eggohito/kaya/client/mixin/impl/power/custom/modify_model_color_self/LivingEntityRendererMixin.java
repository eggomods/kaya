package io.github.eggohito.kaya.client.mixin.impl.power.custom.modify_model_color_self;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.eggohito.kaya.client.util.registry.KayaSharedStateDataKeys;
import io.github.eggohito.kaya.power.custom.ModifyModelColorSelfPower;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.IntUnaryOperator;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState> {

	@Shadow
	public abstract ResourceLocation getTextureLocation(S state);

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("HEAD"))
	void extractModelColorModifierForSelf(T entity, S renderState, float partialTick, CallbackInfo ci) {
		renderState.kaya$setData(KayaSharedStateDataKeys.MODEL_COLOR_MODIFIER_FOR_SELF, color -> ModifyModelColorSelfPower.modify(Minecraft.getInstance().getCameraEntity(), entity, color));
	}

	@WrapOperation(method = "render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
	void modifySelfModelColor(EntityModel<S> model, PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color, Operation<Void> original, S renderState, @Local(argsOnly = true) MultiBufferSource bufferSource) {

		int originalColor = color;
		color = renderState
			.kaya$getDataOrElse(KayaSharedStateDataKeys.MODEL_COLOR_MODIFIER_FOR_SELF, IntUnaryOperator.identity())
			.applyAsInt(color);

		if (originalColor != color) {

			renderState.kaya$setData(KayaSharedStateDataKeys.MODIFIED_MODEL_COLOR, color);

			if (ARGB.alphaFloat(color) < 1.0F) {
				buffer = bufferSource.getBuffer(RenderType.itemEntityTranslucentCull(this.getTextureLocation(renderState)));
			}

		}

		original.call(model, poseStack, buffer, light, overlay, color);
		renderState.kaya$setData(KayaSharedStateDataKeys.MODEL_COLOR_MODIFIER_FOR_SELF, null);

	}

}
