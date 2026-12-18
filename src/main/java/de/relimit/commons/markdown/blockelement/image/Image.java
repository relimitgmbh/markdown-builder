package de.relimit.commons.markdown.blockelement.image;

import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.blockelement.BlockElement;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.span.AbstractHyperLink;

public class Image extends AbstractHyperLink implements BlockElement {

	public Image(final String url, final Object stringifyable) {
		super(url, stringifyable);
	}

	public Image(final String url) {
		this(url, url);
	}

	@Override
	protected String serializeLink(final MarkdownSerializationOptions options) throws MarkdownSerializationException {
		return "!" + super.serializeLink(options);
	}

}
