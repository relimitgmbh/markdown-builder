package de.relimit.commons.markdown.blockelement.list;

import de.relimit.commons.markdown.blockelement.paragraph.Paragraph;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.format.TargetFormats;

public class OrderedListItem extends ListItem {

	private int ordinal;

	public OrderedListItem(final Paragraph title) {
		super(title);
	}

	@Override
	protected String getMarker(final MarkdownSerializationOptions options) {
		return (options.getTargetFormat() == TargetFormats.DEFAULT ? ordinal : ordinal + 1) + ".";
	}

	void setOrdinal(final int ordinal) {
		this.ordinal = ordinal;
	}

}
