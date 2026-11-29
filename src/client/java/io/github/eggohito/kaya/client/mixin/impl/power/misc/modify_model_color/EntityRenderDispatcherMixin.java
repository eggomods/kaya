package io.github.eggohito.kaya.client.mixin.impl.power.misc.modify_model_color;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.eggohito.kaya.client.util.registry.KayaSharedStateDataKeys;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

	@ModifyExpressionValue(method = "render(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/EntityRenderer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;getShadowStrength(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)F"))
	private <S extends EntityRenderState> float blendAlphaToShadow(float original, S state) {

		try {
			return state.kaya$getOptionalData(KayaSharedStateDataKeys.MODIFIED_MODEL_COLOR)
				.map(color -> original * ARGB.alphaFloat(color))
				.orElse(original);
		}

		finally {
			state.kaya$setData(KayaSharedStateDataKeys.MODIFIED_MODEL_COLOR, null);
		}

	}

}
