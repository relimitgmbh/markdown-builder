package de.relimit.commons.markdown.blockelement.list;

import de.relimit.commons.markdown.blockelement.paragraph.Paragraph;
import de.relimit.commons.markdown.builder.MarkdownSerializableAppender;

public class OrderedListBuilder<P> extends
		ListBuilder<P, OrderedListBuilder<P>, OrderedList, OrderedListItemBuilder<OrderedListBuilder<P>>, OrderedListItem> {

	public OrderedListBuilder(final OrderedList element,
			final MarkdownSerializableAppender<P, OrderedList> parentAppender) {
		super(element, parentAppender);
	}

	public OrderedListBuilder() {
		super(new OrderedList());
	}

	@Override
	OrderedListItem createListItem(final Paragraph title) {
		return new OrderedListItem(title);
	}

	@Override
	OrderedListItemBuilder<OrderedListBuilder<P>> createListItemBuilder(final OrderedListItem listItem,
			final MarkdownSerializableAppender<OrderedListBuilder<P>, OrderedListItem> appender) {
		return new OrderedListItemBuilder<>(listItem, appender);
	}

	@Override
	protected OrderedListBuilder<P> getBuilder() {
		return this;
	}

}
