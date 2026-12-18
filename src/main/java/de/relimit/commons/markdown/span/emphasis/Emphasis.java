package de.relimit.commons.markdown.span.emphasis;

import java.util.List;

import de.relimit.commons.markdown.Fences;
import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.format.MarkdownFeature;
import de.relimit.commons.markdown.format.TargetFormat;
import de.relimit.commons.markdown.format.TargetFormats;
import de.relimit.commons.markdown.span.SpanElement;
import de.relimit.commons.markdown.span.SpanElementNode;
import de.relimit.commons.markdown.util.Args;

public class Emphasis extends SpanElementNode implements SpanElement {

	public static enum Type implements EmphasisType {

		BOLD("**"),
		INSERTED("++", MarkdownFeature.INSERTED),
		ITALIC("_"),
		MARKED("==", MarkdownFeature.MARKED),
		STRIKETHROUGH("~~", MarkdownFeature.STRIKETHROUGH),
		SUBSCRIPT("~", MarkdownFeature.SUBSCRIPT),
		SUPERSCRIPT("^", MarkdownFeature.SUPERSCRIPT);

		private final String marker;
		private final MarkdownFeature feature;

		private Type(final String marker) {
			this(marker, null);
		}

		private Type(final String marker, final MarkdownFeature feature) {
			this.feature = feature;
			this.marker = marker;
		}

		@Override
		public String getMarker() {
			return marker;
		}

	}

	private final EmphasisType type;
	private final Fences originalFences;

	private static Fences fromType(final EmphasisType type) {
		Args.notNull(type, "Type");
		final String marker = Args.notNull(type.getMarker(), "Marker");
		return Fences.between(marker, marker);
	}

	public Emphasis(final EmphasisType type, final SpanElement... elements) {
		super(elements);
		this.originalFences = fromType(type);
		this.type = type;
	}

	public Emphasis(final EmphasisType type, final Object... elements) {
		super(elements);
		this.originalFences = fromType(type);
		this.type = type;
	}

	@Override
	public Fences getFences(final MarkdownSerializationOptions options) {
		return type instanceof Type builtIn && options.getTargetFormat() != TargetFormats.DEFAULT
				? options.getTargetFormat().emphasisFences(builtIn)
				: originalFences;
	}

	@Override
	protected Fences resolveFences(final MarkdownSerializationOptions options, final List<String> lines)
			throws MarkdownSerializationException {
		if (options.getTargetFormat() == TargetFormats.DEFAULT || !(type instanceof Type builtIn)) {
			return getFences(options);
		}
		final TargetFormat target = options.getTargetFormat();
		final MarkdownFeature feature = builtIn.feature;
		final boolean requiresHtml = target.requiresInlineHtml(builtIn);
		if (feature == null || (target.supports(feature) && (!requiresHtml || options.allowsInlineHtml()))) {
			return target.prepareEmphasis(builtIn, lines);
		}
		if (!options.useFallback(feature, builtIn == Type.MARKED ? "bold text" : "a textual annotation")) {
			return originalFences;
		}
		return switch (builtIn) {
		case MARKED -> target.emphasisFences(Type.BOLD);
		case INSERTED -> Fences.between("(inserted: ", ")");
		case STRIKETHROUGH -> Fences.between("(deleted: ", ")");
		case SUBSCRIPT -> Fences.between("(sub: ", ")");
		case SUPERSCRIPT -> Fences.between("(sup: ", ")");
		default -> throw new AssertionError(builtIn);
		};
	}

}
