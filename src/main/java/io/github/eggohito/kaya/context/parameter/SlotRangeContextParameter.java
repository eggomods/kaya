package io.github.eggohito.kaya.context.parameter;

import io.github.eggohito.kaya.registry.context.KayaContextParameterTypes;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.resources.ResourceLocation;

public record SlotRangeContextParameter(ResourceLocation name) implements ContextParameter<SlotRangeAccess> {

	@Override
	public Type<?> getType() {
		return KayaContextParameterTypes.SLOT_RANGE;
	}

}
