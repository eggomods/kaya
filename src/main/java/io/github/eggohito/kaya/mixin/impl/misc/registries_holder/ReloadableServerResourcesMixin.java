package io.github.eggohito.kaya.mixin.impl.misc.registries_holder;

import io.github.eggohito.kaya.duck.internal.RegistriesHolder;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.world.flag.FeatureFlagSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Objects;

@Mixin(ReloadableServerResources.class)
public abstract class ReloadableServerResourcesMixin implements RegistriesHolder {

	@Unique
	private HolderLookup.Provider kaya$registries;

	@Override
	public HolderLookup.Provider kaya$getRegistries() {
		return Objects.requireNonNull(this.kaya$registries, this.getClass().getName() + " was not initialized properly!");
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	void cacheRegistries(LayeredRegistryAccess<RegistryLayer> registryAccess, HolderLookup.Provider registries, FeatureFlagSet enabledFeatures, Commands.CommandSelection commandSelection, List<Registry.PendingTags<?>> postponedTags, int functionCompilationLevel, CallbackInfo ci) {
		this.kaya$registries = registries;
	}

}
