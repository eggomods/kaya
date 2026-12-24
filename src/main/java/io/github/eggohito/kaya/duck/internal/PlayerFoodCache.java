package io.github.eggohito.kaya.duck.internal;

import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public interface PlayerFoodCache {

	@Nullable
	default Player kaya$getOwner() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	default void kaya$setOwner(@Nullable Player player) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

}
