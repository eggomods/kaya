package io.github.eggohito.kaya.mixin.access;

import net.minecraft.core.HolderLookup;
import net.minecraft.server.ReloadableServerRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ReloadableServerRegistries.Holder.class)
public interface ReloadableServerRegistriesHolderAccessor {

	@Accessor
	HolderLookup.Provider getRegistries();

}
