package de.relimit.commons.markdown.span.textual;

import de.relimit.commons.markdown.Fences;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;

public class PlainText extends Text {

	/* Basically a full list of all special markdown characters. */
	public static final String ESCAPE_CHARS = "\\`*_{}[]()#+-.!|";

	public PlainText(final Object stringifyable) {
		super(stringifyable);
	}

	@Override
	protected Fences getFences(final MarkdownSerializationOptions options) {
		return Fences.none();
	}

	@Override
	public String getEscapeCharacters() {
		return ESCAPE_CHARS;
	}

}
