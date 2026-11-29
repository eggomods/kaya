package io.github.eggohito.kaya.duck.internal;

import net.minecraft.core.HolderLookup;

public interface RegistriesHolder {

	default HolderLookup.Provider kaya$getRegistries() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

}
