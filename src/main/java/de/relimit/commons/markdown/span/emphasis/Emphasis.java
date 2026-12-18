package de.relimit.commons.markdown.span.emphasis;

import de.relimit.commons.markdown.Fences;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.span.SpanElement;
import de.relimit.commons.markdown.span.SpanElementNode;
import de.relimit.commons.markdown.util.Args;

public class Emphasis extends SpanElementNode implements SpanElement {

	public static enum Type implements EmphasisType {

		BOLD("**"),
		INSERTED("++"),
		ITALIC("_"),
		MARKED("=="),
		STRIKETHROUGH("~~"),
		SUBSCRIPT("~"),
		SUPERSCRIPT("^");

		private final String marker;

		private Type(final String marker) {
			this.marker = marker;
		}

		@Override
		public String getMarker() {
			return marker;
		}

	}

	private final Fences fences;

	private static Fences fromType(final EmphasisType type) {
		Args.notNull(type, "Type");
		final String marker = Args.notNull(type.getMarker(), "Marker");
		return Fences.between(marker, marker);
	}

	public Emphasis(final EmphasisType type, final SpanElement... elements) {
		super(elements);
		this.fences = fromType(type);
	}

	public Emphasis(final EmphasisType type, final Object... elements) {
		super(elements);
		this.fences = fromType(type);
	}

	@Override
	public Fences getFences(final MarkdownSerializationOptions options) {
		return fences;
	}

}
