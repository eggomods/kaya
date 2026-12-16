package io.github.eggohito.kaya.context.visitor;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.Set;

public interface Visitor<T> {

	boolean contains(T element);

	boolean push(T element);

	void pop(T element);

	static <T> Visitor<T> createThreadLocalized() {
		return new Visitor<>() {

			private final ThreadLocal<Set<T>> visited = ThreadLocal.withInitial(ObjectOpenHashSet::new);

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
