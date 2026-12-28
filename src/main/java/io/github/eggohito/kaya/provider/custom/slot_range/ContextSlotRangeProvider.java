package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.parameter.ContextParameter;
import io.github.eggohito.kaya.context.parameter.SlotRangeContextParameter;
import io.github.eggohito.kaya.registry.context.KayaContextParameterTypes;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.Set;

public record ContextSlotRangeProvider(SlotRangeContextParameter parameter) implements SlotRangeProvider {

	public static final MapCodec<ContextSlotRangeProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
		.group(KayaContextParameterTypes.SLOT_RANGE.codec().fieldOf("parameter").forGetter(ContextSlotRangeProvider::parameter))
		.apply(instance, ContextSlotRangeProvider::new)
	);

	public static final Codec<ContextSlotRangeProvider> INLINE_CODEC = KayaContextParameterTypes.SLOT_RANGE.codec().xmap(
		ContextSlotRangeProvider::new,
		ContextSlotRangeProvider::parameter
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, ContextSlotRangeProvider> STREAM_CODEC = StreamCodec.composite(
		KayaContextParameterTypes.SLOT_RANGE.streamCodec(), ContextSlotRangeProvider::parameter,
		ContextSlotRangeProvider::new
	);

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.CONTEXT;
	}

	@Override
	public Optional<SlotRangeAccess> getValue(Context context) {
		return context.getOptional(parameter());
	}

	@Override
	public Set<ContextParameter<?>> getRequiredParameters() {
		return Set.of(parameter());
	}

}
