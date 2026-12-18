package de.relimit.commons.markdown.blockelement.table;

import de.relimit.commons.markdown.builder.MarkdownSerializableAppender;
import de.relimit.commons.markdown.builder.NodeBuilder;

/**
 * @param <P>
 *            The parent builder to continue building on the parent after
 *            {@link #end()}
 */
public class TableBuilder<P> extends NodeBuilder<P, TableBuilder<P>, Table, TableRow> {

	public TableBuilder(final MarkdownSerializableAppender<P, Table> parent) {
		super(new Table(), parent);
	}

	public TableBuilder() {
		super(new Table());
	}

	@Override
	protected TableBuilder<P> getBuilder() {
		return this;
	}

	// General table properties

	public TableBuilder<P> align(final Alignment... alignments) {
		int index = 0;
		for (final Alignment alignment : alignments) {
			align(index, alignment);
			index++;
		}
		return this;
	}

	public TableBuilder<P> align(final int index, final Alignment alignment) {
		getElement().setAlignment(index, alignment);
		return this;
	}

	public TableBuilder<P> defaultAlignment(final Alignment alignment) {
		getElement().setDefaultAlignment(alignment);
		return this;
	}

	public TableBuilder<P> firstRowisHeader() {
		getElement().useFirstRowAsHeader(true);
		return this;
	}

	public TableBuilder<P> firstRowisHeader(final boolean firstRowIsHeader) {
		getElement().useFirstRowAsHeader(firstRowIsHeader);
		return this;
	}

	public TableBuilder<P> minColumnWidth(final int minColumnWidth) {
		getElement().setMinimumColumnWidth(minColumnWidth);
		return this;
	}

	// Rows

	public TableRowBuilder<TableBuilder<P>> startRow() {
		return new TableRowBuilder<>(this::append);
	}

}
