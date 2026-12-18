package de.relimit.commons.markdown.blockelement.admonition;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.blockelement.BlockElement;
import de.relimit.commons.markdown.blockelement.MarkedBlockElementNode;
import de.relimit.commons.markdown.blockelement.paragraph.Paragraph;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.format.MarkdownFeature;
import de.relimit.commons.markdown.format.TargetFormat;
import de.relimit.commons.markdown.format.TargetFormats;
import de.relimit.commons.markdown.format.UnsupportedFeaturePolicy;

/**
 * @see <a href=
 *      "https://squidfunk.github.io/mkdocs-material/reference/admonitions/">https://squidfunk.github.io/mkdocs-material/reference/admonitions/</a>
 */
public class Admonition extends MarkedBlockElementNode<Title> implements BlockElement {

	public static final Type DEFAULT_TYPE = DefaultType.NOTE;

	public static final Expansion DEFAULT_EXPANSION = Expansion.FIXED;

	public static final Display DEFAULT_DISPLAY = Display.BLOCK;

	private static final Set<String> ALERT_TYPES = Set.of("NOTE", "TIP", "IMPORTANT", "WARNING", "CAUTION");

	private Type type;

	private Expansion expansion;

	private Display display;

	public Admonition(final Title title) {
		super(title);
	}

	public Type getType() {
		return type != null ? type : DEFAULT_TYPE;
	}

	public void setType(final Type type) {
		this.type = type;
		invalidateSerialized();
	}

	public Expansion getExpansion() {
		return expansion != null ? expansion : DEFAULT_EXPANSION;
	}

	public void setExpansion(final Expansion expansion) {
		this.expansion = expansion;
		invalidateSerialized();
	}

	public Display getDisplay() {
		return display != null ? display : DEFAULT_DISPLAY;
	}

	public void setDisplay(final Display display) {
		this.display = display;
		invalidateSerialized();
	}

	@Override
	protected Class<Title> getTitleClass() {
		return Title.class;
	}

	@Override
	public List<String> serializeLines(final MarkdownSerializationOptions options)
			throws MarkdownSerializationException {
		final TargetFormat target = options.getTargetFormat();
		if (target == TargetFormats.DEFAULT) {
			return super.serializeLines(options);
		}
		final Expansion requested = Optional.ofNullable(expansion).orElse(options.getDefaultAdmonitionExpansion());
		final boolean details = requested != Expansion.FIXED;
		if (details && !target.supports(MarkdownFeature.COLLAPSIBLE_ADMONITIONS)
				&& !options.useFallback(MarkdownFeature.COLLAPSIBLE_ADMONITIONS, "an expanded note")) {
			return super.serializeLines(options);
		}
		if (!target.supports(MarkdownFeature.INLINE_ADMONITIONS)
				&& Optional.ofNullable(display).orElse(options.getDefaultAdmonitionDisplay()) != Display.BLOCK
				&& !options.useFallback(MarkdownFeature.INLINE_ADMONITIONS, "a block layout")) {
			return super.serializeLines(options);
		}
		if (details && target.supports(MarkdownFeature.COLLAPSIBLE_ADMONITIONS)
				|| target.supports(MarkdownFeature.ADMONITIONS)) {
			return super.serializeLines(options);
		}
		final String qualifier = Optional.ofNullable(type).orElse(options.getDefaultAdmonitionType()).getQualifier();
		final boolean github = target.supports(MarkdownFeature.GITHUB_ALERTS) && !options.isNestedBlock()
				&& ALERT_TYPES.contains(qualifier.toUpperCase(Locale.ROOT));
		if (!github && !options.useFallback(MarkdownFeature.ADMONITIONS, "a labelled blockquote")) {
			return super.serializeLines(options);
		}
		return quote(options, qualifier, github);
	}

	private List<String> quote(final MarkdownSerializationOptions options, final String qualifier, final boolean github)
			throws MarkdownSerializationException {
		final List<String> lines = new ArrayList<>();
		final Paragraph title = new Paragraph();
		title.appendAll((Title) elements.getFirst());
		final String label = String.join(" ", title.serializeLines(options));
		if (github) {
			lines.add("> [!" + qualifier.toUpperCase(Locale.ROOT) + "]");
			if (!label.isEmpty()) {
				lines.add("> **" + label + "**");
			}
		} else {
			final String name = qualifier.isEmpty() ? "Note"
					: qualifier.substring(0, 1).toUpperCase(Locale.ROOT) + qualifier.substring(1);
			lines.add("> **" + name + (label.isEmpty() ? "" : " — " + label) + "**");
		}
		for (final BlockElement child : elements.subList(1, elements.size())) {
			if (!github || !label.isEmpty() || lines.size() > 1) {
				lines.add(">");
			}
			for (final String line : child.serializeLines(options.forNestedBlock())) {
				lines.add(line.isEmpty() ? ">" : "> " + line);
			}
		}
		return lines;
	}

	@Override
	protected String getMarker(final MarkdownSerializationOptions options) {
		final StringBuilder markerBuilder = new StringBuilder();
		final Expansion requested = Optional.ofNullable(expansion).orElse(options.getDefaultAdmonitionExpansion());
		final boolean fixed = !options.getTargetFormat().supports(MarkdownFeature.COLLAPSIBLE_ADMONITIONS)
				&& options.getUnsupportedFeaturePolicy() == UnsupportedFeaturePolicy.FALLBACK;
		markerBuilder.append(fixed ? Expansion.FIXED.getMarker() : requested.getMarker());
		markerBuilder.append(" ");
		markerBuilder.append(Optional.ofNullable(type).orElse(options.getDefaultAdmonitionType()).getQualifier());
		if (options.getTargetFormat().supports(MarkdownFeature.INLINE_ADMONITIONS)
				|| options.getUnsupportedFeaturePolicy() == UnsupportedFeaturePolicy.PASSTHROUGH) {
			Optional.ofNullable(display).orElse(options.getDefaultAdmonitionDisplay()).getDirective()
					.ifPresent(d -> markerBuilder.append(" ").append(d));
		}
		return markerBuilder.toString();
	}

}
