package de.relimit.commons.markdown.blockelement.codeblock;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import de.relimit.commons.markdown.Fences;
import de.relimit.commons.markdown.MarkdownElement;
import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.blockelement.BlockElement;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.format.MarkdownFeature;
import de.relimit.commons.markdown.format.MkDocsFormat;
import de.relimit.commons.markdown.format.TargetFormats;
import de.relimit.commons.markdown.span.textual.Code;
import de.relimit.commons.markdown.span.textual.Textual;
import de.relimit.commons.markdown.util.Strings;

public class CodeBlock extends MarkdownElement implements BlockElement, Textual {

	public static final Language DEFAULT_LANGUAGE = Language.UNKNOWN;

	private CodeBlockLanguage language;

	private final Object stringifyable;

	public CodeBlock(final Object strigyfiable) {
		this.stringifyable = strigyfiable;
	}

	public CodeBlock(final Object strigyfiable, final CodeBlockLanguage language) {
		this(strigyfiable);
		this.language = language;
	}

	@Override
	public Object getStringifyable() {
		return stringifyable;
	}

	/**
	 * @see Code#getEscapeCharacters()
	 */
	@Override
	public String getEscapeCharacters() {
		return "";
	}

	@Override
	public List<String> serializeLines(final MarkdownSerializationOptions options)
			throws MarkdownSerializationException {
		final String code = options.stringify(this);
		if (code.isBlank()) {
			return new ArrayList<>();
		}
		final List<String> lines = new ArrayList<>();
		if (options.getTargetFormat() instanceof MkDocsFormat && options.isNestedBlock()
				&& !options.getTargetFormat().supports(MarkdownFeature.SUPER_FENCES)
				&& options.useFallback(MarkdownFeature.SUPER_FENCES, "an indented code block")) {
			for (final String line : Strings.splitLines(code)) {
				lines.add("    " + line);
			}
			return lines;
		}
		final String fence = options.getTargetFormat() == TargetFormats.DEFAULT ? "```" : Fences.backticks(code, 3);
		lines.add(fence + Optional.ofNullable(language).orElse(options.getDefaultCodeBlockLangauge()).getName());
		lines.addAll(Strings.splitLines(code));
		lines.add(fence);
		return lines;
	}

	public void setLanguage(final CodeBlockLanguage language) {
		this.language = language;
		invalidateSerialized();
	}
}
