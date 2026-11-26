package io.github.eggohito.kaya.client.mixin.impl.power.custom.modify_invisibility;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.eggohito.kaya.client.util.registry.KayaSharedStateDataKeys;
import io.github.eggohito.kaya.power.custom.ModifyInvisibilityPower;
import io.github.eggohito.kaya.util.BooleanSuppliers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends EntityRenderer<T, S> {

	LivingEntityRendererMixin(EntityRendererProvider.Context context) {
		super(context);
	}

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("HEAD"))
	void extractOutlineAndArmorStates(T entity, S renderState, float f, CallbackInfo ci) {

		LocalPlayer viewer = Minecraft.getInstance().player;

		renderState.kaya$setData(KayaSharedStateDataKeys.NO_OUTLINE_WHEN_INVISIBLE, () -> ModifyInvisibilityPower.shouldHideOutline(entity, viewer));
		renderState.kaya$setData(KayaSharedStateDataKeys.NO_ARMOR_WHEN_INVISIBLE, () -> ModifyInvisibilityPower.shouldHideArmor(entity, viewer));

	}

	@ModifyExpressionValue(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;shouldEntityAppearGlowing(Lnet/minecraft/world/entity/Entity;)Z"))
	boolean showOrHideOutlineWhenInvisible(boolean original, @Local(argsOnly = true) S renderState) {

		if (original) {

			try {
				return !renderState.kaya$getDataOrElse(KayaSharedStateDataKeys.NO_OUTLINE_WHEN_INVISIBLE, BooleanSuppliers.ALWAYS_FALSE).getAsBoolean();
			}

			finally {
				renderState.kaya$getDataOrElse(KayaSharedStateDataKeys.NO_OUTLINE_WHEN_INVISIBLE, null);
			}

		}

		return false;

	}

	@WrapWithCondition(method = "render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/RenderLayer;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/EntityRenderState;FF)V"))
	boolean showOrHideArmorFeatureWhenInvisible(RenderLayer<S, M> renderLayer, PoseStack poseStack, MultiBufferSource bufferSource, int light, EntityRenderState renderState, float yRot, float xRot) {

		if (renderLayer instanceof HumanoidArmorLayer<?, ?, ?>) {

			try (ModifyInvisibilityPower.VISITOR) {
				return !renderState.kaya$getDataOrElse(KayaSharedStateDataKeys.NO_ARMOR_WHEN_INVISIBLE, BooleanSuppliers.ALWAYS_FALSE).getAsBoolean();
			}

			finally {
				renderState.kaya$setData(KayaSharedStateDataKeys.NO_ARMOR_WHEN_INVISIBLE, null);
			}

		}

		else {
			return true;
		}

	}

}
