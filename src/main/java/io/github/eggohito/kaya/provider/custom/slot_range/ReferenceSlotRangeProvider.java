package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaSlotRangeProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ReferenceSlotRangeProvider(ResourceLocation value) implements SlotRangeProvider, ReferenceValueProvider<SlotRangeAccess, SlotRangeProvider> {

	public static final MapCodec<ReferenceSlotRangeProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceSlotRangeProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceSlotRangeProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceSlotRangeProvider::new);

	@Override
	public @NotNull Kind<SlotRangeProvider> referencedKind() {
		return KayaValueProviderKinds.SLOT_RANGE;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<SlotRangeProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.SLOT_RANGE_PROVIDER;
	}

	@Override
	public @NotNull SlotRangeProvider.Type<?> getType() {
		return KayaSlotRangeProviderTypes.REFERENCE;
	}

}
