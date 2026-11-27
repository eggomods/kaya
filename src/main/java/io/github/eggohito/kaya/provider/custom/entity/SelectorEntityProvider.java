package io.github.eggohito.kaya.provider.custom.entity;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.codec.KayaCodecs;
import io.github.eggohito.kaya.codec.KayaStreamCodecs;
import io.github.eggohito.kaya.config.KayaCommonConfig;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.registry.provider.KayaEntityProviderTypes;
import io.github.eggohito.kaya.util.ParsedArgument;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Consumer;

public record SelectorEntityProvider(ParsedArgument<EntitySelector> selector) implements EntityProvider {

	public static final MapCodec<SelectorEntityProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
		.group(KayaCodecs.ENTITY_SELECTOR.fieldOf("selector").forGetter(SelectorEntityProvider::selector))
		.apply(instance, SelectorEntityProvider::new)
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, SelectorEntityProvider> STREAM_CODEC = StreamCodec.composite(
		KayaStreamCodecs.ENTITY_SELECTOR, SelectorEntityProvider::selector,
		SelectorEntityProvider::new
	);

	@Override
	public EntityProvider.@NotNull Type<?> getType() {
		return KayaEntityProviderTypes.SELECTOR;
	}

	@Override
	public Optional<Entity> getValue(Context context) {

		Level level = context.level();
		MinecraftServer server = level.getServer();

		if (server == null) {
			return Optional.empty();
		}

		//noinspection UnstableApiUsage
		CommandSourceStack source = server.createCommandSourceStack()
			.withSource(KayaCommonConfig.INSTANCE.command.get().showOutput() ? server : CommandSource.NULL)
			.withPermission(KayaCommonConfig.INSTANCE.command.get().permissionLevel());

		return selector()
			.optionalResult()
			.flatMap(selector -> findEntity(source, selector, context.forChild(".selector")::reportProblem));

	}

	@Override
	public void validate(ContextValidator validator) {
		EntityProvider.super.validate(validator);
		selector().validate(validator.forChild(".selector"));
	}

	private Optional<Entity> findEntity(CommandSourceStack source, EntitySelector selector, Consumer<String> onError) {

		try {
			return Optional.of(selector.findSingleEntity(source));
		}

		catch (CommandSyntaxException e) {
			onError.accept(e.getMessage());
			return Optional.empty();
		}

	}

}
