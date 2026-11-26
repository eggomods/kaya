package io.github.eggohito.kaya.client.duck;

import io.github.eggohito.kaya.client.util.SharedStateDataKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 *  <p>A substitute with minimal implementation for Fabric's API (with {@code FabricRenderState} and
 *  {@code RenderStateDataKey}) since it's currently only available for Minecraft versions newer than 1.21.5.</p>
 *
 *  <p>This interface is injected to the following classes and implemented with mixin:</p>
 *  <ul>
 *      <li>{@link net.minecraft.client.renderer.entity.state.EntityRenderState}</li>
 *  </ul>
 */
//  TODO: Use Fabric's API once ported over to newer Minecraft versions
public interface KayaSharedStateData {

	@Nullable
	default <T> T kaya$getNullableData(SharedStateDataKey<T> key) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	default <T> Optional<T> kaya$getOptionalData(SharedStateDataKey<T> key) {
		return Optional.ofNullable(this.kaya$getNullableData(key));
	}

	@NotNull
	default <T> T kaya$getData(SharedStateDataKey<T> key) {
		return this.kaya$getOptionalData(key).orElseThrow(() -> new IllegalArgumentException(key + " doesn't have any corresponding data!"));
	}

	default <T> T kaya$getDataOrElse(SharedStateDataKey<T> key, T fallback) {
		return this.kaya$getOptionalData(key).orElse(fallback);
	}

	default <T> void kaya$setData(SharedStateDataKey<T> key, @Nullable T data) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	default void kaya$clearData() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

}
