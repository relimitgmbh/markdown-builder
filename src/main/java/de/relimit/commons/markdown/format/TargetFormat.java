package de.relimit.commons.markdown.format;

import java.util.List;

import de.relimit.commons.markdown.Fences;
import de.relimit.commons.markdown.span.emphasis.Emphasis.Type;
import de.relimit.commons.markdown.span.textual.Textual;

/** A Markdown destination. Implementations should be immutable and reusable. */
public interface TargetFormat {
	String getName();

	boolean supports(MarkdownFeature feature);

	/** Whether the native representation of this emphasis needs inline HTML. */
	default boolean requiresInlineHtml(final Type type) {
		return false;
	}

	/** Delimiters for native emphasis. Use stars for intraword italics. */
	default Fences emphasisFences(final Type type) {
		final String marker = type == Type.ITALIC ? "*" : type.getMarker();
		return Fences.between(marker, marker);
	}

	/**
	 * Prepare the mutable, rendered lines before enclosing them in delimiters.
	 */
	default Fences prepareEmphasis(final Type type, final List<String> lines) {
		return emphasisFences(type);
	}

	/**
	 * GFM splits cells before parsing code spans. Python-Markdown parses the
	 * spans first.
	 */
	default boolean escapeCodePipes() {
		return true;
	}

	default String escapeText(final Textual element, final String text, final boolean tableCell) {
		final StringBuilder result = new StringBuilder();
		final String special = element.getEscapeCharacters();
		for (int index = 0; index < text.length(); index++) {
			final char c = text.charAt(index);
			switch (c) {
			case '&' -> result.append("&amp;");
			case '<' -> result.append("&lt;");
			case '>' -> result.append("&gt;");
			case '~', '^', '=' -> result.append("&#").append((int) c).append(';');
			default -> {
				if (special.indexOf(c) >= 0 && (c != '|' || tableCell)) {
					result.append('\\');
				}
				result.append(c);
			}
			}
		}
		return result.toString();
	}
}
