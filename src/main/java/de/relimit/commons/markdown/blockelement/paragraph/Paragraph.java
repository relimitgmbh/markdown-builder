package de.relimit.commons.markdown.blockelement.paragraph;

import de.relimit.commons.markdown.Fences;
import de.relimit.commons.markdown.blockelement.BlockElement;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.span.SpanElement;
import de.relimit.commons.markdown.span.SpanElementNode;

public class Paragraph extends SpanElementNode implements BlockElement {

	public Paragraph() {
	}

	public Paragraph(final Object stringifyable) {
		super(stringifyable);
	}

	public Paragraph(final Object... elements) {
		super(elements);
	}

	public Paragraph(final SpanElement... elements) {
		super(elements);
	}

	public Paragraph(final SpanElement element) {
		super(element);
	}

	public Paragraph(final String text) {
		super(text);
	}

	@Override
	public Fences getFences(final MarkdownSerializationOptions options) {
		return Fences.none();
	}

}
