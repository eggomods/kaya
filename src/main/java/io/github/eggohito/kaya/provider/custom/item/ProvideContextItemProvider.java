package io.github.eggohito.kaya.provider.custom.item;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaItemProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public record ProvideContextItemProvider(ItemProvider value, ContextParameterMap parameters) implements ItemProvider, ProvideContextValueProvider<ItemStack, ItemProvider> {

	public static final MapCodec<ProvideContextItemProvider> CODEC = ProvideContextValueProvider.mapCodec(ItemProvider.CODEC, ProvideContextItemProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextItemProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(ItemProvider.STREAM_CODEC, ProvideContextItemProvider::new);

	@Override
	public @NotNull ItemProvider.Type<?> getType() {
		return KayaItemProviderTypes.PROVIDE_CONTEXT;
	}

}
