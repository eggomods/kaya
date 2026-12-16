package io.github.eggohito.kaya.provider.custom.item;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaItemProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public record ReferenceItemProvider(ResourceLocation value) implements ItemProvider, ReferenceValueProvider<ItemStack, ItemProvider> {

	public static final MapCodec<ReferenceItemProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceItemProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceItemProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceItemProvider::new);

	@Override
	public @NotNull Kind<ItemProvider> referencedKind() {
		return KayaValueProviderKinds.ITEM;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<ItemProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.ITEM_PROVIDER;
	}

	@Override
	public @NotNull ItemProvider.Type<?> getType() {
		return KayaItemProviderTypes.REFERENCE;
	}

}
