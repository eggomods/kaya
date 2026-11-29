package io.github.eggohito.kaya.duck.internal;

import io.github.eggohito.kaya.network.packet.clientbound.ClientboundUpdatePowerRecipeDisplays;
import io.github.eggohito.kaya.power.PowerIdentifier;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public interface PowerRecipeDisplayHolder {

	default Int2ObjectMap<PowerIdentifier> kaya$getPowerIdsByIndex() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	default void kaya$setPowerIdsByIndex(Int2ObjectMap<PowerIdentifier> powerIdsByIndex) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	default void kaya$sync(ServerPlayer recipient) {
		ServerPlayNetworking.send(recipient, new ClientboundUpdatePowerRecipeDisplays(this.kaya$getPowerIdsByIndex()));
	}

}
