package io.github.eggohito.kaya.registry;

import io.github.eggohito.kaya.util.ParsedArgument;
import net.minecraft.Util;
import net.minecraft.commands.arguments.item.ComponentPredicateParser;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;

public final class KayaArgumentParsers {

	public static final ParsedArgument.Parser<ItemPredicateArgument.Result> ITEM_PREDICATE = new ParsedArgument.Parser<>(
		registries -> ComponentPredicateParser.createGrammar(new ItemPredicateArgument.Context(registries)).mapResult(list -> Util.allOf(list)::test)
	);

}
