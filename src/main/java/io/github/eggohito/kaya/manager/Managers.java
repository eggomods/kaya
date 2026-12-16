package io.github.eggohito.kaya.manager;

import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.event.RegistriesFrozenCallback;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Supplier;

public final class Managers {

	public static final ResourceLocation EVENT_PHASE = Kaya.id("phase/managers");
	public static final Managers INSTANCE = new Managers();

	private final Object2ObjectLinkedOpenHashMap<ResourceKey<? extends Registry<?>>, Manager<?>> managers = new Object2ObjectLinkedOpenHashMap<>();
	private boolean frozen = false;

	private Managers() {
		RegistriesFrozenCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, EVENT_PHASE);
		RegistriesFrozenCallback.EVENT.register(EVENT_PHASE, this::freeze);
	}

	public <V, M extends Manager<V>> M getOrThrow(ResourceKey<? extends Registry<V>> key) {
		//noinspection unchecked
		return Objects.requireNonNull((M) this.managers.get(key), "Unknown manager: \"%s\"".formatted(key.location()));
	}

	public <V, M extends Manager<V>> Managers registerLazy(ResourceKey<? extends Registry<V>> key, Supplier<@NotNull M> managerSupplier) {

		if (this.frozen) {
			throw new IllegalStateException("Tried registering manager \"%s\" when managers are already frozen!".formatted(key.location()));
		}

		else if (this.contains(key)) {
			throw new IllegalArgumentException("Tried registering duplicate manager \"%s\"".formatted(key.location()));
		}

		else {
			this.managers.put(key, managerSupplier.get());
			return this;
		}

	}

	public <V, M extends Manager<V>> Managers register(ResourceKey<? extends Registry<V>> key, @NotNull M manager) {
		return registerLazy(key, () -> manager);
	}

	public <V> boolean contains(ResourceKey<? extends Registry<V>> key) {
		return this.managers.containsKey(key);
	}

	private void freeze() {

		if (this.frozen) {
			return;
		}

		for (var entry : this.managers.object2ObjectEntrySet()) {

			var key = entry.getKey();
			var manager = entry.getValue();

			Kaya.LOGGER.debug("Initializing manager \"{}\"...", key.location());
			manager.init();

		}

		this.managers.trim();
		this.frozen = true;

	}

}
