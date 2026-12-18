package de.relimit.commons.markdown.format;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import de.relimit.commons.markdown.Fences;
import de.relimit.commons.markdown.span.emphasis.Emphasis.Type;

/** Python-Markdown with MkDocs defaults and explicitly selected extensions. */
public final class MkDocsFormat implements TargetFormat {
	private final Set<MarkdownFeature> features;

	private MkDocsFormat(final Set<MarkdownFeature> features) {
		this.features = Set.copyOf(features);
	}

	@Override
	public String getName() {
		return "MkDocs";
	}

	@Override
	public boolean supports(final MarkdownFeature feature) {
		return features.contains(feature);
	}

	@Override
	public boolean escapeCodePipes() {
		return false;
	}

	@Override
	public Fences emphasisFences(final Type type) {
		return type == Type.INSERTED ? Fences.between("^^", "^^") : TargetFormat.super.emphasisFences(type);
	}

	@Override
	public Fences prepareEmphasis(final Type type, final List<String> lines) {
		if (type == Type.SUBSCRIPT || type == Type.SUPERSCRIPT) {
			lines.replaceAll(line -> line.replace(" ", "\\ "));
		}
		// Python-Markdown misreads inner strong emphasis when both use stars.
		if (type == Type.ITALIC && lines.stream().anyMatch(line -> line.contains("**"))) {
			return Fences.between("_", "_");
		}
		return emphasisFences(type);
	}

	public static Builder builder() {
		return new Builder();
	}

	public static final class Builder {
		private final EnumSet<MarkdownFeature> features = EnumSet.of(MarkdownFeature.TABLES,
				MarkdownFeature.INLINE_HTML);

		private Builder() {
		}

		public Builder admonitions() {
			features.add(MarkdownFeature.ADMONITIONS);
			features.add(MarkdownFeature.INLINE_ADMONITIONS);
			return this;
		}

		public Builder details() {
			features.add(MarkdownFeature.COLLAPSIBLE_ADMONITIONS);
			features.add(MarkdownFeature.INLINE_ADMONITIONS);
			return this;
		}

		public Builder superFences() {
			features.add(MarkdownFeature.SUPER_FENCES);
			return this;
		}

		public Builder taskLists() {
			features.add(MarkdownFeature.TASK_LISTS);
			return this;
		}

		public Builder tilde() {
			features.add(MarkdownFeature.STRIKETHROUGH);
			features.add(MarkdownFeature.SUBSCRIPT);
			return this;
		}

		public Builder caret() {
			features.add(MarkdownFeature.INSERTED);
			features.add(MarkdownFeature.SUPERSCRIPT);
			return this;
		}

		public Builder mark() {
			features.add(MarkdownFeature.MARKED);
			return this;
		}

		public MkDocsFormat build() {
			return new MkDocsFormat(features);
		}
	}
}
