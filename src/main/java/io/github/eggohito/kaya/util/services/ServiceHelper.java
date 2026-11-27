package io.github.eggohito.kaya.util.services;

import io.github.eggohito.kaya.Kaya;

import java.util.Optional;
import java.util.ServiceLoader;
import java.util.function.Consumer;

public final class ServiceHelper {

	public static <T> T load(Class<T> serviceClass) {
		return ServiceLoader.load(serviceClass, ServiceHelper.class.getClassLoader())
			.findFirst()
			.orElseThrow(() -> new IllegalStateException("No services found for " + serviceClass.getName()));
	}

	public static <T> Optional<T> loadOptionally(Class<T> serviceClass, Consumer<Throwable> onError) {

		try {
			return Optional.of(load(serviceClass));
		}

		catch (Throwable t) {
			onError.accept(t);
			return Optional.empty();
		}

	}

	public static <T> Optional<T> loadOptionally(Class<T> serviceClass) {
		return loadOptionally(serviceClass, throwable -> Kaya.LOGGER.debug("Could not load service for {}\n{}", serviceClass.getName(), throwable));
	}

}
