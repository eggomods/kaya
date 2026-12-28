package io.github.eggohito.kaya.registry.provider;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.provider.custom.slot_range.*;
import io.github.eggohito.kaya.registry.KayaRegistries;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public final class KayaSlotRangeProviderTypes {

	public static final SlotRangeProvider.Type<CompositeSlotRangeProvider> COMPOSITE = registerInternal("composite", CompositeSlotRangeProvider.CODEC, CompositeSlotRangeProvider.STREAM_CODEC);
	public static final SlotRangeProvider.Type<CompositeConditionalSlotRangeProvider> COMPOSITE_CONDITIONAL = registerInternal("conditional/composite", CompositeConditionalSlotRangeProvider.CODEC, CompositeConditionalSlotRangeProvider.STREAM_CODEC);
	public static final SlotRangeProvider.Type<ConditionalSlotRangeProvider> CONDITIONAL = registerInternal("conditional", ConditionalSlotRangeProvider.CODEC, ConditionalSlotRangeProvider.STREAM_CODEC);
	public static final SlotRangeProvider.Type<ContextSlotRangeProvider> CONTEXT = registerInternal("context", ContextSlotRangeProvider.CODEC, ContextSlotRangeProvider.STREAM_CODEC);
	public static final SlotRangeProvider.Type<ProvideContextSlotRangeProvider> PROVIDE_CONTEXT = registerInternal("provide_context" ,ProvideContextSlotRangeProvider.CODEC, ProvideContextSlotRangeProvider.STREAM_CODEC);
	public static final SlotRangeProvider.Type<ReferenceSlotRangeProvider> REFERENCE = registerInternal("reference", ReferenceSlotRangeProvider.CODEC, ReferenceSlotRangeProvider.STREAM_CODEC);
	public static final SlotRangeProvider.Type<SingletonSlotRangeProvider> SINGLETON = registerInternal("singleton", SingletonSlotRangeProvider.CODEC, SingletonSlotRangeProvider.STREAM_CODEC);
	public static final SlotRangeProvider.Type<WeightedSlotRangeProvider> WEIGHTED = registerInternal("weighted", WeightedSlotRangeProvider.CODEC, WeightedSlotRangeProvider.STREAM_CODEC);

	public static final SlotRangeProvider.Type<FromBlockSlotRangeProvider> FROM_BLOCK = registerInternal("from_block", FromBlockSlotRangeProvider.CODEC, FromBlockSlotRangeProvider.STREAM_CODEC);
	public static final SlotRangeProvider.Type<FromEntitySlotRangeProvider> FROM_ENTITY = registerInternal("from_entity", FromEntitySlotRangeProvider.CODEC, FromEntitySlotRangeProvider.STREAM_CODEC);
	public static final SlotRangeProvider.Type<FromPowerSlotRangeProvider> FROM_POWER = registerInternal("from_power", FromPowerSlotRangeProvider.CODEC, FromPowerSlotRangeProvider.STREAM_CODEC);

	public static void registerAll() {

	}

	public static <P extends SlotRangeProvider> SlotRangeProvider.Type<P> register(ResourceLocation id, MapCodec<P> mapCodec, StreamCodec<RegistryFriendlyByteBuf, P> streamCodec) {
		return Registry.register(KayaRegistries.SLOT_RANGE_PROVIDER_TYPE, id, new SlotRangeProvider.Type<>(mapCodec, streamCodec));
	}

	private static <P extends SlotRangeProvider> SlotRangeProvider.Type<P> registerInternal(String path, MapCodec<P> mapCodec, StreamCodec<RegistryFriendlyByteBuf, P> streamCodec) {
		return register(Kaya.id(path), mapCodec, streamCodec);
	}

}
