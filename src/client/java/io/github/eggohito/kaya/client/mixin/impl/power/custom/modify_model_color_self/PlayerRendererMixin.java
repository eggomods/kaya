package io.github.eggohito.kaya.client.mixin.impl.power.custom.modify_model_color_self;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.eggohito.kaya.duck.internal.EntityCache;
import io.github.eggohito.kaya.power.custom.ModifyModelColorSelfPower;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin implements EntityCache {

	@WrapOperation(method = "renderHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"))
	void modifyArmModelColor(ModelPart armPart, PoseStack poseStack, VertexConsumer buffer, int light, int overlay, Operation<Void> original) {

		int color = ModifyModelColorSelfPower.modifyArm(Minecraft.getInstance().player, -1);

		if (color != -1) {
			armPart.render(poseStack, buffer, light, overlay, color);
		}

		else {
			original.call(armPart, poseStack, buffer, light, overlay);
		}

	}

}
