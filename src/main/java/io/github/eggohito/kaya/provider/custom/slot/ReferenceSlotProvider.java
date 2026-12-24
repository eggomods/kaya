package io.github.eggohito.kaya.provider.custom.slot;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaSlotProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SlotAccess;
import org.jetbrains.annotations.NotNull;

public record ReferenceSlotProvider(ResourceLocation value) implements SlotProvider, ReferenceValueProvider<SlotAccess, SlotProvider> {

	public static final MapCodec<ReferenceSlotProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceSlotProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceSlotProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceSlotProvider::new);

	@Override
	public @NotNull Kind<SlotProvider> referencedKind() {
		return KayaValueProviderKinds.SLOT;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<SlotProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.SLOT_PROVIDER;
	}

	@Override
	public @NotNull SlotProvider.Type<?> getType() {
		return KayaSlotProviderTypes.REFERENCE;
	}

}
