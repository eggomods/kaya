package io.github.eggohito.kaya.util;

import java.util.Optional;
import java.util.function.Function;

public final class OptionalUtil {

	public static <O, N> Function<O, Optional<N>> flatCast(Class<N> typeClass) {
		return o -> typeClass.isInstance(o)
			? Optional.of(typeClass.cast(o))
			: Optional.empty();
	} 

}
