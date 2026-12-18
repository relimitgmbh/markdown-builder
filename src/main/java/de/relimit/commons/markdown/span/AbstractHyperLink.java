package de.relimit.commons.markdown.span;

import java.util.ArrayList;
import java.util.List;

import de.relimit.commons.markdown.MarkdownElement;
import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.format.TargetFormats;
import de.relimit.commons.markdown.span.textual.PlainText;
import de.relimit.commons.markdown.span.textual.Textual;

public abstract class AbstractHyperLink extends MarkdownElement implements Textual {

	private final String url;

	private final Object stringifyable;

	public AbstractHyperLink(final String url, final Object stringifyable) {
		this.url = url;
		this.stringifyable = stringifyable;
	}

	public AbstractHyperLink(final String url) {
		this(url, url);
	}

	@Override
	public Object getStringifyable() {
		return stringifyable;
	}

	@Override
	public String getEscapeCharacters() {
		return PlainText.ESCAPE_CHARS;
	}

	protected String getUrl() {
		return url;
	}

	protected String serializeLink(final MarkdownSerializationOptions options) throws MarkdownSerializationException {
		final StringBuilder sb = new StringBuilder();
		final String text = options.getTargetFormat() != TargetFormats.DEFAULT
				&& stringifyable instanceof SpanElement label ? label.serialize(options) : options.stringify(this);
		sb.append("[").append(text).append("]");
		final String destination = options.getTargetFormat() == TargetFormats.DEFAULT ? url
				: url.replace(" ", "%20").replace("(", "%28").replace(")", "%29").replace("|", "%7C")
						.replace("<", "%3C").replace(">", "%3E").replace("\n", "%0A").replace("\r", "%0D");
		sb.append("(").append(destination).append(")");
		return sb.toString();
	}

	@Override
	public List<String> serializeLines(final MarkdownSerializationOptions options)
			throws MarkdownSerializationException {
		final List<String> lines = new ArrayList<>();
		lines.add(serializeLink(options));
		return lines;
	}

}
