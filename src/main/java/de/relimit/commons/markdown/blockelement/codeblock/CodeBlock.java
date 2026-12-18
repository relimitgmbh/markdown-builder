package de.relimit.commons.markdown.blockelement.codeblock;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import de.relimit.commons.markdown.MarkdownElement;
import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.blockelement.BlockElement;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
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
		// TODO escape?
		final String code = options.stringify(this);
		if (code.isBlank()) {
			return new ArrayList<>();
		}
		final List<String> lines = new ArrayList<>();
		lines.add("```" + Optional.ofNullable(language).orElse(options.getDefaultCodeBlockLangauge()).getName());
		// We checked that the code is not empty. Should return at least one line.
		lines.addAll(Strings.splitLines(code));
		lines.add("```");
		return lines;
	}

	public void setLanguage(final CodeBlockLanguage language) {
		this.language = language;
		invalidateSerialized();
	}
}
