package de.relimit.commons.markdown.format;

import static de.relimit.commons.markdown.format.MarkdownFeature.ADMONITIONS;
import static de.relimit.commons.markdown.format.MarkdownFeature.COLLAPSIBLE_ADMONITIONS;
import static de.relimit.commons.markdown.format.MarkdownFeature.GITHUB_ALERTS;
import static de.relimit.commons.markdown.format.MarkdownFeature.HEADERLESS_TABLES;
import static de.relimit.commons.markdown.format.MarkdownFeature.INLINE_ADMONITIONS;
import static de.relimit.commons.markdown.format.MarkdownFeature.INLINE_HTML;
import static de.relimit.commons.markdown.format.MarkdownFeature.INSERTED;
import static de.relimit.commons.markdown.format.MarkdownFeature.MARKED;
import static de.relimit.commons.markdown.format.MarkdownFeature.STRIKETHROUGH;
import static de.relimit.commons.markdown.format.MarkdownFeature.SUBSCRIPT;
import static de.relimit.commons.markdown.format.MarkdownFeature.SUPERSCRIPT;
import static de.relimit.commons.markdown.format.MarkdownFeature.TABLES;
import static de.relimit.commons.markdown.format.MarkdownFeature.TASK_LISTS;

import java.util.Set;

import de.relimit.commons.markdown.Fences;
import de.relimit.commons.markdown.span.emphasis.Emphasis.Type;

public enum TargetFormats implements TargetFormat {
	/** Historical syntax, including extensions from multiple dialects. */
	DEFAULT(TABLES, HEADERLESS_TABLES, TASK_LISTS, STRIKETHROUGH, INSERTED, MARKED, SUBSCRIPT, SUPERSCRIPT, ADMONITIONS,
			INLINE_ADMONITIONS, COLLAPSIBLE_ADMONITIONS, INLINE_HTML),
	/** Portable Markdown based on CommonMark 0.31.2. */
	COMMONMARK,
	/** GitHub Flavored Markdown syntax. */
	GFM(TABLES, TASK_LISTS, STRIKETHROUGH, INLINE_HTML),
	/**
	 * GitHub platform additions, including alerts and HTML subscripts and
	 * superscripts.
	 */
	GITHUB(TABLES, TASK_LISTS, STRIKETHROUGH, GITHUB_ALERTS, INLINE_HTML, SUBSCRIPT, SUPERSCRIPT);

	private final Set<MarkdownFeature> features;

	TargetFormats(final MarkdownFeature... features) {
		this.features = Set.of(features);
	}

	@Override
	public String getName() {
		return name();
	}

	@Override
	public boolean supports(final MarkdownFeature feature) {
		return features.contains(feature);
	}

	@Override
	public boolean requiresInlineHtml(final Type type) {
		return this == GITHUB && (type == Type.SUBSCRIPT || type == Type.SUPERSCRIPT);
	}

	@Override
	public Fences emphasisFences(final Type type) {
		if (this == DEFAULT) {
			return Fences.between(type.getMarker(), type.getMarker());
		}
		if (this == GITHUB && type == Type.SUBSCRIPT) {
			return Fences.between("<sub>", "</sub>");
		}
		if (this == GITHUB && type == Type.SUPERSCRIPT) {
			return Fences.between("<sup>", "</sup>");
		}
		return TargetFormat.super.emphasisFences(type);
	}
}
