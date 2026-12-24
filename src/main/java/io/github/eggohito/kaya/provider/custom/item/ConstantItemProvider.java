package io.github.eggohito.kaya.provider.custom.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.registry.provider.KayaItemProviderTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record ConstantItemProvider(ItemStack value) implements ItemProvider {

	public static final MapCodec<ConstantItemProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
		.group(ItemStack.STRICT_CODEC.fieldOf("value").forGetter(ConstantItemProvider::value))
		.apply(instance, ConstantItemProvider::new)
	);

	public static final Codec<ConstantItemProvider> INLINE_CODEC = ItemStack.STRICT_CODEC.xmap(
		ConstantItemProvider::new,
		ConstantItemProvider::value
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, ConstantItemProvider> STREAM_CODEC = StreamCodec.composite(
		ItemStack.OPTIONAL_STREAM_CODEC, ConstantItemProvider::value,
		ConstantItemProvider::new
	);

	@Override
	public @NotNull Type<?> getType() {
		return KayaItemProviderTypes.CONSTANT;
	}

	@Override
	public Optional<ItemStack> getValue(Context context) {
		return Optional.of(value());
	}

}
