package io.github.eggohito.kaya.client.mixin.impl.misc.shared_state_data;

import io.github.eggohito.kaya.client.duck.EntityRenderCache;
import io.github.eggohito.kaya.client.duck.KayaSharedStateData;
import io.github.eggohito.kaya.client.util.SharedStateDataKey;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements EntityRenderCache, KayaSharedStateData {

	@Unique
	private Reference2ObjectOpenHashMap<SharedStateDataKey<?>, Object> kaya$data;

	@Override
	public @Nullable <T> T kaya$getNullableData(SharedStateDataKey<T> key) {
		//noinspection unchecked
		return this.kaya$data != null
			? (T) this.kaya$data.get(key)
			: null;
	}

	@Override
	public <T> void kaya$setData(SharedStateDataKey<T> key, @Nullable T data) {

		if (this.kaya$data == null) {
			this.kaya$data = new Reference2ObjectOpenHashMap<>();
		}

		if (data == null) {
			this.kaya$data.remove(key);
		}

		else {
			this.kaya$data.put(key, data);
		}

	}

	@Override
	public void kaya$clearData() {

		if (this.kaya$data == null) {
			return;
		}

		this.kaya$data.clear();
		this.kaya$data.trim();

	}

	@Override
	public int kaya$getColor() {
		throw new UnsupportedOperationException("Use methods from KayaSharedStateData instead!");
	}

	@Override
	public void kaya$setColor(int color) {
		throw new UnsupportedOperationException("Use methods from KayaSharedStateData instead!");
	}

	@Override
	public Entity kaya$getEntity() {
		throw new UnsupportedOperationException("Use methods from KayaSharedStateData instead!");
	}

	@Override
	public void kaya$setEntity(@Nullable Entity entity) {
		throw new UnsupportedOperationException("Use methods from KayaSharedStateData instead!");
	}

}
