package de.relimit.commons.markdown.blockelement;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import de.relimit.commons.markdown.Indentable;
import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.Node;
import de.relimit.commons.markdown.blockelement.quotes.Blockquotes;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.format.TargetFormats;
import de.relimit.commons.markdown.util.Strings;

public abstract class BlockElementNode extends Node<BlockElement> implements Indentable {

	public static final String INDENT = Strings.fill(4, ' ');

	private int indentationLevel = 0;

	protected BlockElementNode(final int indentationLevel) {
		this.indentationLevel = indentationLevel;
	}

	@Override
	public int getIndentationLevel() {
		return indentationLevel;
	}

	@Override
	public void setIndentationLevel(final int indentationLevel) {
		this.indentationLevel = indentationLevel;
		for (final BlockElement element : elements) {
			// crawl the tree and reset all indentation levels
			if (element instanceof Indentable) {
				((Indentable) element).setIndentationLevel(1);
			}
		}
	}

	protected String getIndent() {
		return Strings.fill(getIndentationLevel(), INDENT);
	}

	private boolean isQuoted(final BlockElement blockElement) {
		return blockElement instanceof Blockquotes;
	}

	protected List<String> serializeFirstElement(final BlockElement element, final MarkdownSerializationOptions options)
			throws MarkdownSerializationException {
		return serializeElement(element, options);
	}

	protected List<String> serializeElement(final BlockElement element, final MarkdownSerializationOptions options)
			throws MarkdownSerializationException {
		return element.serializeLines(options).stream().map(l -> getIndent() + l).collect(Collectors.toList());
	}

	@Override
	public List<String> serializeLines(final MarkdownSerializationOptions options)
			throws MarkdownSerializationException {
		final List<String> lines = new ArrayList<>();
		BlockElement predecessor = null;
		for (final BlockElement element : elements) {
			/*
			 * Add an extra line between block elements.
			 */
			if (predecessor == null) {
				// First element
				lines.addAll(serializeFirstElement(element, options));
			} else {
				/*
				 * Special handling of quoted blocks. The blank lines between
				 * the block elements are inserted by this node. We therefore
				 * need to check if two consecutive blocks are quoted and quote
				 * the blank line in between to get seamless quoting.
				 */
				final boolean insertQuote = isQuoted(predecessor) && isQuoted(element);
				if (options.getTargetFormat() == TargetFormats.DEFAULT) {
					lines.add(getIndent() + (insertQuote ? Blockquotes.QUOTE_INDICATOR : ""));
				} else {
					lines.add(insertQuote ? getIndent() + ">" : "");
				}
				// Not the first element
				lines.addAll(serializeElement(element, options));
			}

			predecessor = element;
		}
		return lines;
	}

}
