package io.github.eggohito.kaya.provider.custom.string;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.codec.KayaStreamCodecs;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.context.ContextValidator;
import io.github.eggohito.kaya.registry.provider.KayaStringProviderTypes;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record ReplaceStringProvider(StringProvider input, Map<Pattern, StringProvider> replacements, Optional<StringProvider> fallback) implements StringProvider {

	private static final Codec<Map<Pattern, StringProvider>> REPLACEMENT_CODEC = ExtraCodecs.strictUnboundedMap(ExtraCodecs.PATTERN, StringProvider.CODEC);
	private static final StreamCodec<RegistryFriendlyByteBuf, Map<Pattern, StringProvider>> REPLACEMENT_STREAM_CODEC = ByteBufCodecs.map(Object2ObjectOpenHashMap::new, KayaStreamCodecs.PATTERN, StringProvider.STREAM_CODEC);

	public static final MapCodec<ReplaceStringProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		StringProvider.CODEC.fieldOf("input").forGetter(ReplaceStringProvider::input),
		REPLACEMENT_CODEC.fieldOf("replacements").forGetter(ReplaceStringProvider::replacements),
		StringProvider.CODEC.optionalFieldOf("fallback").forGetter(ReplaceStringProvider::fallback)
	).apply(instance, ReplaceStringProvider::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ReplaceStringProvider> STREAM_CODEC = StreamCodec.composite(
		StringProvider.STREAM_CODEC, ReplaceStringProvider::input,
		REPLACEMENT_STREAM_CODEC, ReplaceStringProvider::replacements,
		ByteBufCodecs.optional(StringProvider.STREAM_CODEC), ReplaceStringProvider::fallback,
		ReplaceStringProvider::new
	);

	@Override
	public @NotNull StringProvider.Type<?> getType() {
		return KayaStringProviderTypes.REPLACE;
	}

	@Override
	public Optional<String> getValue(Context context) {
		return input().getValue(context.forChild(".input"))
			.map(input -> this.findAndReplaceMatches(context, input)
				.orElse(input));
	}

	@Override
	public void validate(ContextValidator validator) {

		StringProvider.super.validate(validator);
		ContextValidator replacementValidator = validator.forChild(".replacements");

		input().validate(validator.forChild(".input"));
		replacements().forEach((regex, replacementProvider) -> replacementProvider.validate(replacementValidator.forChild(".\"" + regex.pattern() + "\"")));
		fallback().ifPresent(fallback -> fallback.validate(validator.forChild(".fallback")));

	}

	private Optional<String> findAndReplaceMatches(Context context, String input) {

		String replaced = input;
		Context replacementContext = context.forChild(".replacements");

		for (var entry : replacements().entrySet()) {

			Pattern regex = entry.getKey();
			Matcher matcher = regex.matcher(replaced);

			if (!matcher.find()) {
				continue;
			}

			Context regexContext = replacementContext.forChild(".\"" + regex.pattern() + "\"");
			Optional<String> replacement = entry.getValue().getValue(regexContext);

			try {

				if (replacement.isPresent()) {
					replaced = matcher.replaceAll(replacement.orElseThrow());
				}

			}

			catch (Throwable t) {
				regexContext.reportProblem(t.getMessage());
			}

		}

		return replaced.equals(input)
			? fallback().flatMap(fallback -> fallback.getValue(context.forChild(".fallback")))
			: Optional.of(replaced);

	}

}
