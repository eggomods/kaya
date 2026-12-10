package io.github.eggohito.kaya.manager;

import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.event.RegistriesFrozenCallback;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;

public final class Managers {

	public static final ResourceLocation EVENT_PHASE = Kaya.id("phase/managers");
	public static final Managers INSTANCE = new Managers();

	private final Object2ObjectLinkedOpenHashMap<ResourceKey<? extends Manager>, Manager> managers = new Object2ObjectLinkedOpenHashMap<>();
	private boolean frozen = false;

	private Managers() {
		RegistriesFrozenCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, EVENT_PHASE);
		RegistriesFrozenCallback.EVENT.register(EVENT_PHASE, this::freeze);
	}

	public <M extends Manager> M getOrThrow(ResourceKey<M> key) {
		//noinspection unchecked
		return (M) Objects.requireNonNull(this.managers.get(key), "Unknown manager: \"" + key.location() + "\"");
	}

	public <M extends Manager> Managers register(ResourceKey<M> key, M manager) {

		if (this.frozen) {
			throw new IllegalStateException("Tried registering manager \"%s\" when managers are already frozen!".formatted(key.location()));
		}

		else if (this.managers.putIfAbsent(key, manager) != null) {
			throw new IllegalArgumentException("Tried registering duplicate manager \"%s\"!".formatted(key.location()));
		}

		else {
			return this;
		}

	}

	private void freeze() {

		if (this.frozen) {
			return;
		}

		this.frozen = true;
		this.managers.values().forEach(Manager::init);

		this.managers.trim();

	}

}
