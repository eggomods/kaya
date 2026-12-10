package io.github.eggohito.kaya;

import io.github.eggohito.kaya.action.manager.ServerActionManager;
import io.github.eggohito.kaya.command.ActionCommand;
import io.github.eggohito.kaya.command.ConditionCommand;
import io.github.eggohito.kaya.command.PowerCommand;
import io.github.eggohito.kaya.command.ResourceCommand;
import io.github.eggohito.kaya.condition.manager.ServerConditionManager;
import io.github.eggohito.kaya.config.KayaCommonConfig;
import io.github.eggohito.kaya.duck.internal.CommandStorageExtension;
import io.github.eggohito.kaya.duck.internal.PowerRecipeDisplayHolder;
import io.github.eggohito.kaya.event.ServerResourceLoadingEvents;
import io.github.eggohito.kaya.integration.CommonConfigIntegrations;
import io.github.eggohito.kaya.integration.PowerIntegrations;
import io.github.eggohito.kaya.key.manager.ServerKeyStateManager;
import io.github.eggohito.kaya.manager.Managers;
import io.github.eggohito.kaya.network.KayaServerboundPacketListener;
import io.github.eggohito.kaya.network.packet.KayaPackets;
import io.github.eggohito.kaya.network.packet.clientbound.ClientboundClearCachedLogsPacket;
import io.github.eggohito.kaya.power.manager.ServerPowerManager;
import io.github.eggohito.kaya.registry.*;
import io.github.eggohito.kaya.registry.area.KayaAreaTypes;
import io.github.eggohito.kaya.registry.attachment.KayaEntityAttachments;
import io.github.eggohito.kaya.registry.context.KayaContextParameterTypes;
import io.github.eggohito.kaya.registry.context.KayaContextParameters;
import io.github.eggohito.kaya.registry.manager.KayaManagerKeys;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderKinds;
import io.github.eggohito.kaya.registry.provider.KayaValueProviderTypes;
import io.github.eggohito.kaya.registry.recipe.KayaRecipeBookCategories;
import io.github.eggohito.kaya.registry.recipe.KayaRecipeSerializers;
import io.github.eggohito.kaya.tag.manager.ServerNestedTagManager;
import io.github.eggohito.kaya.util.alias.ResourceLocationAlias;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

import java.util.Set;

public final class Kaya implements ModInitializer {

	public static final String MOD_NAMESPACE = "kaya";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAMESPACE);

	public static final ResourceLocationAlias GLOBAL_ALIASES = new ResourceLocationAlias();

	static final Set<String> CACHED_LOGS = new ObjectOpenHashSet<>();
	static boolean embedded;

	@Override
	public void onInitialize() {

		CommonConfigIntegrations.init();
		ModContainer mod = FabricLoader.getInstance()
			.getModContainer(MOD_NAMESPACE)
			.orElseThrow();

		embedded = mod.getContainingMod().isPresent();

		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) -> {

			var rootNode = dispatcher.getRoot();
			var baseNode = Commands.literal(MOD_NAMESPACE).build();

			PowerCommand.register(rootNode);
			PowerCommand.register(baseNode);

			ActionCommand.register(buildContext, rootNode);
			ActionCommand.register(buildContext, baseNode);

			ConditionCommand.register(buildContext, rootNode);
			ConditionCommand.register(buildContext, baseNode);

			ResourceCommand.register(rootNode);
			ResourceCommand.register(baseNode);

			rootNode.addChild(baseNode);

		});

		KayaPackets.registerAll();
		KayaServerboundPacketListener.init();

		KayaContextParameterTypes.registerAll();

		KayaValueProviderKinds.registerAll();
		KayaValueProviderTypes.registerAll();

		KayaArgumentTypes.registerAll();
		KayaComponentContents.registerAll();
		KayaContainerMenuTypes.registerAll();
		KayaParticleTypes.registerAll();
		KayaDataProviders.registerAll();

		KayaRecipeSerializers.registerAll();
		KayaRecipeBookCategories.registerAll();

		KayaEntityAttachments.registerAll();

		KayaAreaTypes.registerAll();
		KayaComparisonTypes.registerAll();
		KayaColorTypes.registerAll();
		KayaModifierTypes.registerAll();
		KayaHudElementTypes.registerAll();

		KayaActionTypes.registerAll();
		KayaConditionTypes.registerAll();
		KayaPowerTypes.registerAll();

		PowerIntegrations.init();
		KayaContextParameters.registerAll();

		if (FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER) {
			registerManagers();
		}

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
			((CommandStorageExtension) server.getCommandStorage()).kaya$sync(server, false)
		);

		ServerTickEvents.START_SERVER_TICK.register(server ->
			((CommandStorageExtension) server.getCommandStorage()).kaya$sync(server, true)
		);

		ServerResourceLoadingEvents.RELOAD.register((player, joined) ->
			((PowerRecipeDisplayHolder) player.server.getRecipeManager()).kaya$sync(player)
		);

		ServerLifecycleEvents.START_DATA_PACK_RELOAD.register((server, resourceManager) -> {
			CACHED_LOGS.clear();
			server.getPlayerList().getPlayers().forEach(player -> ServerPlayNetworking.send(player, ClientboundClearCachedLogsPacket.INSTANCE));
		});

	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_NAMESPACE, path);
	}

	@SuppressWarnings("UnstableApiUsage")
	public static boolean performStandaloneHandshake() {
		return KayaCommonConfig.INSTANCE.performHandshake.get().toBoolean(!embedded);
	}

	public static void logOnce(Level level, String message) {

		if (CACHED_LOGS.add(message)) {
			LOGGER.atLevel(level).log(message);
		}

	}

	private static void registerManagers() {
		Managers.INSTANCE
			.register(KayaManagerKeys.ACTION, new ServerActionManager())
			.register(KayaManagerKeys.CONDITION, new ServerConditionManager())
			.register(KayaManagerKeys.POWER, new ServerPowerManager())
			.register(KayaManagerKeys.KEY_STATE, new ServerKeyStateManager())
			.register(KayaManagerKeys.NESTED_TAG, new ServerNestedTagManager());
	}

}
