package io.github.eggohito.kaya.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.eggohito.kaya.client.mixin.access.WingsLayerAccessor;
import io.github.eggohito.kaya.client.util.registry.KayaSharedStateDataKeys;
import io.github.eggohito.kaya.power.custom.ModifyElytraRenderPower;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceLocation;

/**
 * 	A modified version of {@link WingsLayer}, which easily allows for rendering wings from powers
 */
public class PowerWingsLayer<S extends HumanoidRenderState, M extends EntityModel<S>> extends WingsLayer<S, M> {

	private final ElytraModel adultModel;
	private final ElytraModel babyModel;
	private final EquipmentLayerRenderer equipmentRenderer;

	public PowerWingsLayer(RenderLayerParent<S, M> renderer, EntityModelSet models, EquipmentLayerRenderer equipmentRenderer) {
		super(renderer, models, equipmentRenderer);
		this.adultModel = new ElytraModel(models.bakeLayer(ModelLayers.ELYTRA));
		this.babyModel = new ElytraModel(models.bakeLayer(ModelLayers.ELYTRA_BABY));
		this.equipmentRenderer = equipmentRenderer;
	}

	@Override
	public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, S renderState, float yRot, float xRot) {

		ModifyElytraRenderPower.RenderTask renderTask = renderState.kaya$getNullableData(KayaSharedStateDataKeys.POWER_ELYTRA_RENDER_TASK);

		if (renderTask == null) {
			return;
		}

		ResourceLocation playerElytraTexture = WingsLayerAccessor.callGetPlayerElytraTexture(renderState);
		ElytraModel elytraModel = renderState.isBaby ? this.babyModel : adultModel;

		poseStack.pushPose();
		poseStack.translate(0.0F, 0.0F, 0.125F);

		elytraModel.setupAnim(renderState);

		renderTask.run((assetId, stack) -> this.equipmentRenderer.renderLayers(
			EquipmentClientInfo.LayerType.WINGS,
			assetId,
			elytraModel,
			stack,
			poseStack,
			bufferSource,
			packedLight,
			playerElytraTexture
		));

		poseStack.popPose();

	}

}
