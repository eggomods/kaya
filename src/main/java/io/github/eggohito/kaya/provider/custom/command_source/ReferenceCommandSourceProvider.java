package io.github.eggohito.kaya.provider.custom.command_source;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.provider.ReferenceValueProvider;
import io.github.eggohito.kaya.registry.KayaRegistryKeys;
import io.github.eggohito.kaya.registry.provider.KayaCommandSourceProviderTypes;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ReferenceCommandSourceProvider(ResourceLocation value) implements CommandSourceProvider, ReferenceValueProvider<CommandSourceStack, CommandSourceProvider> {

	public static final MapCodec<ReferenceCommandSourceProvider> CODEC = ReferenceValueProvider.mapCodec(ReferenceCommandSourceProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ReferenceCommandSourceProvider> STREAM_CODEC = ReferenceValueProvider.streamCodec(ReferenceCommandSourceProvider::new);

	@Override
	public @NotNull Kind<CommandSourceProvider> referencedKind() {
		return KayaValueProviderKinds.COMMAND_SOURCE;
	}

	@Override
	public @NotNull ResourceKey<? extends Registry<CommandSourceProvider>> referencedRegistryKey() {
		return KayaRegistryKeys.COMMAND_SOURCE_PROVIDER;
	}

	@Override
	public @NotNull CommandSourceProvider.Type<?> getType() {
		return KayaCommandSourceProviderTypes.REFERENCE;
	}

}
