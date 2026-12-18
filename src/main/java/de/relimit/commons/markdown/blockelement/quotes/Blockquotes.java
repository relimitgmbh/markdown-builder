package de.relimit.commons.markdown.blockelement.quotes;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import de.relimit.commons.markdown.MarkdownElement;
import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.blockelement.BlockElement;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.util.Args;

public class Blockquotes extends MarkdownElement implements BlockElement {

	public static final String QUOTE_INDICATOR = "> ";

	private final BlockElement quotedElement;

	public Blockquotes(final BlockElement quotedElement) {
		this.quotedElement = Args.notNull(quotedElement, "Quoted element");
	}

	@Override
	public List<String> serializeLines(final MarkdownSerializationOptions options)
			throws MarkdownSerializationException {
		return quotedElement.serializeLines(options.forNestedBlock()).stream().map(s -> QUOTE_INDICATOR + s)
				/*
				 * Calling methods might need to manipulate the list. Make sure
				 * it is an ArrayList.
				 */
				.collect(Collectors.toCollection(ArrayList::new));
	}

}
