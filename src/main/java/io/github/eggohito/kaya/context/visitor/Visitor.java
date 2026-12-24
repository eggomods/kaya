package io.github.eggohito.kaya.context.visitor;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public interface Visitor<T> {

	boolean contains(T element);

	boolean push(T element);

	void pop(T element);

	static <T> Visitor<T> createThreadLocalized() {
		return new Visitor<>() {

			private final ThreadLocal<Set<T>> visited = ThreadLocal.withInitial(() -> Collections.newSetFromMap(new IdentityHashMap<>()));

			@Override
			public boolean contains(T element) {
				return visited.get().contains(element);
			}

			@Override
			public boolean push(T element) {
				return visited.get().add(element);
			}

			@Override
			public void pop(T element) {
                visited.get().remove(element);
			}

		};
	}

}
