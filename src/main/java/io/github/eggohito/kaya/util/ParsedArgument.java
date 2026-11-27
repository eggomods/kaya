package io.github.eggohito.kaya.util;

import com.google.common.base.Suppliers;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import io.github.eggohito.kaya.context.ContextValidatable;
import io.github.eggohito.kaya.context.ContextValidator;
import io.netty.buffer.ByteBuf;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.parsing.packrat.commands.CommandArgumentParser;
import net.minecraft.world.flag.FeatureFlags;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public final class ParsedArgument<A> implements ContextValidatable {

	private final String input;
	private final Supplier<DataResult<A>> resultSupplier;

	private ParsedArgument(String input, Supplier<DataResult<A>> resultSupplier) {
		this.input = input;
		this.resultSupplier = Suppliers.memoize(resultSupplier::get);
	}

	public <T extends ArgumentType<A>> ParsedArgument(HolderLookup.Provider registries, Function<HolderLookup.Provider, T> getter, String input) {
		this(input, () -> parseWithArgument(getter.apply(registries), input));
	}

	public ParsedArgument(HolderLookup.Provider registries, Factory<A> parser, String input) {
		this(input, () -> parseWithParser(parser.create(registries), input));
	}

	public String input() {
		return input;
	}

	public DataResult<A> result() {
		return resultSupplier.get();
	}

	public Optional<A> optionalResult() {
		return result().resultOrPartial();
	}

	/**
	 *  Use {@link #result()} or {@link #optionalResult()} to handle the parsed result safely
	 */
	@Deprecated(forRemoval = true)
	public A argument() {
		return result().getPartialOrThrow();
	}

	@Override
	public void validate(ContextValidator validator) {
		resultSupplier.get().resultOrPartial(validator::reportProblem);
	}

	public static <A, T extends ArgumentType<A>> Codec<ParsedArgument<A>> codecWithContext(Function<HolderLookup.Provider, T> getter) {
		return new Codec<>() {

			@Override
			public <I> DataResult<Pair<ParsedArgument<A>, I>> decode(DynamicOps<I> ops, I input) {
				return CodecUtil.getRegistriesAsResult(ops)
					.flatMap(registries -> Codec.STRING.parse(ops, input)
						.map(string -> Pair.of(new ParsedArgument<>(registries, getter, string), input)));
			}

			@Override
			public <O> DataResult<O> encode(ParsedArgument<A> parsed, DynamicOps<O> ops, O prefix) {
				return Codec.STRING.encode(parsed.input(), ops, prefix);
			}

		};
	}

	public static <A, T extends ArgumentType<A>> Codec<ParsedArgument<A>> codecWithSimpleContext(Function<CommandBuildContext, T> getter) {
		return codecWithContext(provider -> getter.apply(CommandBuildContext.simple(provider, FeatureFlags.DEFAULT_FLAGS)));
	}

	public static <A, T extends ArgumentType<A>> StreamCodec<RegistryFriendlyByteBuf, ParsedArgument<A>> streamCodecWithContext(Function<HolderLookup.Provider, T> getter) {
		return new StreamCodec<>() {

			@Override
			public @NotNull ParsedArgument<A> decode(RegistryFriendlyByteBuf buffer) {
				return new ParsedArgument<>(buffer.registryAccess(), getter, buffer.readUtf());
			}

			@Override
			public void encode(RegistryFriendlyByteBuf buffer, ParsedArgument<A> parsed) {
				buffer.writeUtf(parsed.input());
			}

		};
	}

	public static <A, T extends ArgumentType<A>> StreamCodec<RegistryFriendlyByteBuf, ParsedArgument<A>> streamCodecWithSimpleContext(Function<CommandBuildContext, T> getter) {
		return streamCodecWithContext(provider -> getter.apply(CommandBuildContext.simple(provider, FeatureFlags.DEFAULT_FLAGS)));
	}

	public static <A, T extends ArgumentType<A>> Codec<ParsedArgument<A>> codec(T argumentType) {
		return Codec.STRING.xmap(input -> new ParsedArgument<>(input, () -> parseWithArgument(argumentType, input)), ParsedArgument::input);
	}

	public static <B extends ByteBuf, A, T extends ArgumentType<A>> StreamCodec<B, ParsedArgument<A>> streamCodec(T argumentType) {
		return ByteBufCodecs.STRING_UTF8.map(input -> new ParsedArgument<>(input, () -> parseWithArgument(argumentType, input)), ParsedArgument::input).cast();
	}

	public static <A> Codec<ParsedArgument<A>> codecWithParser(Factory<A> parserFactory) {
		return new Codec<>() {

			@Override
			public <T> DataResult<Pair<ParsedArgument<A>, T>> decode(DynamicOps<T> ops, T input) {
				return CodecUtil.getRegistriesAsResult(ops)
					.flatMap(registries -> Codec.STRING.parse(ops, input)
						.map(string -> Pair.of(new ParsedArgument<>(registries, parserFactory, string), input)));
			}

			@Override
			public <T> DataResult<T> encode(ParsedArgument<A> parsed, DynamicOps<T> ops, T prefix) {
				return Codec.STRING.encode(parsed.input(), ops, prefix);
			}

		};
	}

	public static <A> StreamCodec<RegistryFriendlyByteBuf, ParsedArgument<A>> streamCodecWithParser(Factory<A> parserFactory) {
		return new StreamCodec<>() {

			@Override
			public @NotNull ParsedArgument<A> decode(RegistryFriendlyByteBuf buffer) {
				return new ParsedArgument<>(buffer.registryAccess(), parserFactory, buffer.readUtf());
			}

			@Override
			public void encode(RegistryFriendlyByteBuf buffer, ParsedArgument<A> parsed) {
				buffer.writeUtf(parsed.input());
			}

		};
	}

	private static <A, T extends ArgumentType<A>> DataResult<A> parseWithArgument(T type, String input) {

		try {
			return DataResult.success(type.parse(new StringReader(input)));
		}

		catch (CommandSyntaxException e) {
			return DataResult.error(e::getMessage);
		}

	}

	private static <A, P extends CommandArgumentParser<A>> DataResult<A> parseWithParser(P parser, String input) {

		try {
			return DataResult.success(parser.parseForCommands(new StringReader(input)));
		}

		catch (CommandSyntaxException e) {
			return DataResult.error(e::getMessage);
		}

	}

	public record Parser<A>(Factory<A> factory, Codec<ParsedArgument<A>> codec, StreamCodec<RegistryFriendlyByteBuf, ParsedArgument<A>> streamCodec) {

		public Parser(Factory<A> factory) {
			this(factory, codecWithParser(factory), streamCodecWithParser(factory));
		}

	}

	@FunctionalInterface
	public interface Factory<A> {
		CommandArgumentParser<A> create(HolderLookup.Provider registries);
	}

}
