package io.github.eggohito.kaya.provider.custom.slot_range;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.codec.MultiAlternativeCodec;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.provider.ValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistries;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import io.github.eggohito.kaya.util.SlotRangeAccess;
import io.github.eggohito.kaya.util.alias.FixedRegistryAlias;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public interface SlotRangeProvider extends ValueProvider<SlotRangeAccess> {

	Codec<SlotRangeProvider> CODEC = new MultiAlternativeCodec<>(Type.CODEC.dispatch(SlotRangeProvider::getType, Type::mapCodec), ContextSlotRangeProvider.INLINE_CODEC);

	StreamCodec<RegistryFriendlyByteBuf, SlotRangeProvider> STREAM_CODEC = Type.STREAM_CODEC.dispatch(SlotRangeProvider::getType, Type::streamCodec);

	@Override
	@NotNull SlotRangeProvider.Type<?> getType();

	@Override
	default @NotNull Kind<?> getKind() {
		return KayaValueProviderKinds.SLOT_RANGE;
	}

	default SlotRangeAccess getSlots(Context context) {
		return this.getValue(context).orElse(SlotRangeAccess.EMPTY);
	}

	record Type<P extends SlotRangeProvider>(MapCodec<P> mapCodec, StreamCodec<RegistryFriendlyByteBuf, P> streamCodec) implements ValueProvider.Type<P> {

		public static final FixedRegistryAlias<Type<?>> ALIASES = FixedRegistryAlias.of(KayaRegistries.SLOT_RANGE_PROVIDER_TYPE, Kaya.GLOBAL_ALIASES);

		public static final Codec<Type<?>> CODEC = ALIASES.createCodec(Kaya.MOD_NAMESPACE);

		public static final StreamCodec<RegistryFriendlyByteBuf, Type<?>> STREAM_CODEC = ALIASES.createRegistryStreamCodec();

	}

}
