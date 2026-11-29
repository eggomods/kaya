package io.github.eggohito.kaya.client.util.registry;

import io.github.eggohito.kaya.client.util.SharedStateDataKey;
import io.github.eggohito.kaya.power.custom.ModifyElytraRenderPower;

import java.util.function.BooleanSupplier;
import java.util.function.IntUnaryOperator;

public final class KayaSharedStateDataKeys {

	//  used by the modify/model/color/* power types
	public static final SharedStateDataKey<Integer> MODIFIED_MODEL_COLOR = new SharedStateDataKey<>(() -> "kaya:modified_model_color");
	public static final SharedStateDataKey<IntUnaryOperator> MODEL_COLOR_MODIFIER_FOR_OTHERS = new SharedStateDataKey<>(() -> "kaya:model_color_modifier_for_others");
	public static final SharedStateDataKey<IntUnaryOperator> MODEL_COLOR_MODIFIER_FOR_SELF = new SharedStateDataKey<>(() -> "kaya:model_color_modifier_for_self");

	//  used by the modify_elytra_render power type
	public static final SharedStateDataKey<ModifyElytraRenderPower.RenderTask> POWER_ELYTRA_RENDER_TASK = new SharedStateDataKey<>(() -> "kaya:power_elytra_render_task");

	//  used by the modify/invisiblity power type
	public static final SharedStateDataKey<BooleanSupplier> NO_OUTLINE_WHEN_INVISIBLE = new SharedStateDataKey<>(() -> "kaya:no_outline_when_invisible");
	public static final SharedStateDataKey<BooleanSupplier> NO_ARMOR_WHEN_INVISIBLE = new SharedStateDataKey<>(() -> "kaya:no_armor_when_invisible");

	//  used by the modify/shaking power type
	public static final SharedStateDataKey<BooleanSupplier> LET_EM_SHAKE = new SharedStateDataKey<>(() -> "kaya:let_em_shake");

}
