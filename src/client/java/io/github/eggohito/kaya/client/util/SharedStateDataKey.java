package io.github.eggohito.kaya.client.util;

import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public record SharedStateDataKey<T>(Supplier<String> name) {

	@Override
	public @NotNull String toString() {
		return "SharedStateKey(" + name().get() + ")";
	}

}
