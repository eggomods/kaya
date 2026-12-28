package io.github.eggohito.kaya.registry;

import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.action.Action;
import io.github.eggohito.kaya.action.ActionHolder;
import io.github.eggohito.kaya.area.Area;
import io.github.eggohito.kaya.color.Color;
import io.github.eggohito.kaya.comparison.Comparison;
import io.github.eggohito.kaya.condition.Condition;
import io.github.eggohito.kaya.container_menu.ContainerMenu;
import io.github.eggohito.kaya.context.parameter.ContextParameter;
import io.github.eggohito.kaya.hud.element.HudElement;
import io.github.eggohito.kaya.key.KeyState;
import io.github.eggohito.kaya.modifier.Modifier;
import io.github.eggohito.kaya.power.Power;
import io.github.eggohito.kaya.power.PowerHolder;
import io.github.eggohito.kaya.power.global.GlobalPowerSet;
import io.github.eggohito.kaya.provider.ValueProvider;
import io.github.eggohito.kaya.provider.custom.block.BlockProvider;
import io.github.eggohito.kaya.provider.custom.bool.BooleanProvider;
import io.github.eggohito.kaya.provider.custom.box.BoxProvider;
import io.github.eggohito.kaya.provider.custom.command_source.CommandSourceProvider;
import io.github.eggohito.kaya.provider.custom.damage_source.DamageSourceProvider;
import io.github.eggohito.kaya.provider.custom.direction.DirectionProvider;
import io.github.eggohito.kaya.provider.custom.effect.EffectProvider;
import io.github.eggohito.kaya.provider.custom.entity.EntityProvider;
import io.github.eggohito.kaya.provider.custom.item.ItemProvider;
import io.github.eggohito.kaya.provider.custom.nbt.NbtProvider;
import io.github.eggohito.kaya.provider.custom.number.FloatProvider;
import io.github.eggohito.kaya.provider.custom.number.IntProvider;
import io.github.eggohito.kaya.provider.custom.slot.SlotProvider;
import io.github.eggohito.kaya.provider.custom.slot_range.SlotRangeProvider;
import io.github.eggohito.kaya.provider.custom.string.StringProvider;
import io.github.eggohito.kaya.provider.custom.vec3.Vec3Provider;
import io.github.eggohito.kaya.tag.NestedTag;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public final class KayaRegistryKeys {

	public static final ResourceKey<Registry<PowerHolder<?>>> POWER = create("power");
	public static final ResourceKey<Registry<GlobalPowerSet>> GLOBAL_POWER_SET = create("global_power_set");

	public static final ResourceKey<Registry<ActionHolder<?>>> ACTION = create("action");
	public static final ResourceKey<Registry<Condition>> CONDITION = create("condition");

	public static final ResourceKey<Registry<KeyState>> KEY_STATE = create("key_state");
	public static final ResourceKey<Registry<NestedTag<?>>> NESTED_TAG = create("nested_tag");

	public static final ResourceKey<Registry<BlockProvider>> BLOCK_PROVIDER = create("provider/block");
	public static final ResourceKey<Registry<BooleanProvider>> BOOLEAN_PROVIDER = create("provider/boolean");
	public static final ResourceKey<Registry<BoxProvider>> BOX_PROVIDER = create("provider/box");
	public static final ResourceKey<Registry<CommandSourceProvider>> COMMAND_SOURCE_PROVIDER = create("provider/command_source");
	public static final ResourceKey<Registry<DamageSourceProvider>> DAMAGE_SOURCE_PROVIDER = create("provider/damage_source");
	public static final ResourceKey<Registry<DirectionProvider>> DIRECTION_PROVIDER = create("provider/direction");
	public static final ResourceKey<Registry<EffectProvider>> EFFECT_PROVIDER = create("provider/effect");
	public static final ResourceKey<Registry<EntityProvider>> ENTITY_PROVIDER = create("provider/entity");
	public static final ResourceKey<Registry<FloatProvider>> FLOAT_PROVIDER = create("provider/float");
	public static final ResourceKey<Registry<IntProvider>> INT_PROVIDER = create("provider/int");
	public static final ResourceKey<Registry<ItemProvider>> ITEM_PROVIDER = create("provider/item");
	public static final ResourceKey<Registry<NbtProvider>> NBT_PROVIDER = create("provider/nbt");
	public static final ResourceKey<Registry<SlotProvider>> SLOT_PROVIDER = create("provider/slot");
	public static final ResourceKey<Registry<SlotRangeProvider>> SLOT_RANGE_PROVIDER = create("provider/slot_range");
	public static final ResourceKey<Registry<StringProvider>> STRING_PROVIDER = create("provider/string");
	public static final ResourceKey<Registry<Vec3Provider>> VEC3_PROVIDER = create("provider/vec3");

	public static final ResourceKey<Registry<Power.Type<?>>> POWER_TYPE = create("type/power");
	public static final ResourceKey<Registry<Action.Type<?>>> ACTION_TYPE = create("type/action");
	public static final ResourceKey<Registry<Condition.Type<?>>> CONDITION_TYPE = create("type/condition");

	public static final ResourceKey<Registry<BlockProvider.Type<?>>> BLOCK_PROVIDER_TYPE = create("type/provider/block");
	public static final ResourceKey<Registry<BooleanProvider.Type<?>>> BOOLEAN_PROVIDER_TYPE = create("type/provider/boolean");
	public static final ResourceKey<Registry<BoxProvider.Type<?>>> BOX_PROVIDER_TYPE = create("type/provider/box");
	public static final ResourceKey<Registry<CommandSourceProvider.Type<?>>> COMMAND_SOURCE_PROVIDER_TYPE = create("type/provider/command_source");
	public static final ResourceKey<Registry<DamageSourceProvider.Type<?>>> DAMAGE_SOURCE_PROVIDER_TYPE = create("type/provider/damage_source");
	public static final ResourceKey<Registry<DirectionProvider.Type<?>>> DIRECTION_PROVIDER_TYPE = create("type/provider/direction");
	public static final ResourceKey<Registry<EffectProvider.Type<?>>> EFFECT_PROVIDER_TYPE = create("type/provider/effect");
	public static final ResourceKey<Registry<EntityProvider.Type<?>>> ENTITY_PROVIDER_TYPE = create("type/provider/entity");
	public static final ResourceKey<Registry<FloatProvider.Type<?>>> FLOAT_PROVIDER_TYPE = create("type/provider/float");
	public static final ResourceKey<Registry<IntProvider.Type<?>>> INT_PROVIDER_TYPE = create("type/provider/int");
	public static final ResourceKey<Registry<ItemProvider.Type<?>>> ITEM_PROVIDER_TYPE = create("type/provider/item");
	public static final ResourceKey<Registry<NbtProvider.Type<?>>> NBT_PROVIDER_TYPE = create("type/provider/nbt");
	public static final ResourceKey<Registry<SlotProvider.Type<?>>> SLOT_PROVIDER_TYPE = create("type/provider/slot");
	public static final ResourceKey<Registry<SlotRangeProvider.Type<?>>> SLOT_RANGE_PROVIDER_TYPE = create("type/provider/slot_range");
	public static final ResourceKey<Registry<StringProvider.Type<?>>> STRING_PROVIDER_TYPE = create("type/provider/string");
	public static final ResourceKey<Registry<Vec3Provider.Type<?>>> VEC3_PROVIDER_TYPE = create("type/provider/vec3");

	public static final ResourceKey<Registry<Area.Type<?>>> AREA_TYPE = create("type/area");
	public static final ResourceKey<Registry<Color.Type<?>>> COLOR_TYPE = create("type/color");
	public static final ResourceKey<Registry<Comparison.Type<?>>> COMPARISON_TYPE = create("type/comparison");
	public static final ResourceKey<Registry<ContainerMenu.Type<?>>> CONTAINER_MENU_TYPE = create("type/container_menu");
	public static final ResourceKey<Registry<HudElement.Type<?>>> HUD_ELEMENT_TYPE = create("type/hud_element");
	public static final ResourceKey<Registry<Modifier.Type<?>>> MODIFIER_TYPE = create("type/modifier");

	public static final ResourceKey<Registry<ContextParameter.Type<?>>> CONTEXT_PARAMETER_TYPE = create("type/parameter");
	public static final ResourceKey<Registry<ValueProvider.Kind<?>>> VALUE_PROVIDER_KIND = create("kind/provider");

	private static <T> ResourceKey<Registry<T>> create(String path) {
		return ResourceKey.createRegistryKey(Kaya.id(path));
	}

}
