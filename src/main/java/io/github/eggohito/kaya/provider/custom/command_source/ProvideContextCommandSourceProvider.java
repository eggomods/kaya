package io.github.eggohito.kaya.provider.custom.command_source;

import com.mojang.serialization.MapCodec;
import io.github.eggohito.kaya.context.ContextParameterMap;
import io.github.eggohito.kaya.provider.ProvideContextValueProvider;
import io.github.eggohito.kaya.registry.provider.KayaCommandSourceProviderTypes;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record ProvideContextCommandSourceProvider(CommandSourceProvider value, ContextParameterMap parameters) implements CommandSourceProvider, ProvideContextValueProvider<CommandSourceStack, CommandSourceProvider> {

	public static final MapCodec<ProvideContextCommandSourceProvider> CODEC = ProvideContextValueProvider.mapCodec(CommandSourceProvider.CODEC, ProvideContextCommandSourceProvider::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ProvideContextCommandSourceProvider> STREAM_CODEC = ProvideContextValueProvider.streamCodec(CommandSourceProvider.STREAM_CODEC, ProvideContextCommandSourceProvider::new);

	@Override
	public @NotNull CommandSourceProvider.Type<?> getType() {
		return KayaCommandSourceProviderTypes.PROVIDE_CONTEXT;
	}

}
