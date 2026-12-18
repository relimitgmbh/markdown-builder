package de.relimit.commons.markdown.blockelement.table;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.Node;
import de.relimit.commons.markdown.blockelement.table.Table.TableMetrics;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.util.Strings;

public class TableRow extends Node<TableCell> {

	public static final String SEPARATOR = "|";
	public static final String WHITESPACE = " ";

	private Table parent;

	public TableRow() {
	}

	public TableRow(final List<TableCell> columns) {
		columns.forEach(this::append);
	}

	private Optional<TableRow> getHeaderRow() {
		return getParent().flatMap(Table::getHeaderRow);
	}

	private boolean roomForMore() {
		return getHeaderRow().map(row -> size() < row.size()).orElse(true);
	}

	private boolean overflow() {
		return getHeaderRow().map(row -> size() > row.size()).orElse(false);
	}

	private Optional<Integer> getColumnLimit() {
		return getHeaderRow().map(TableRow::size);
	}

	@Override
	protected TableCell gateKeep(final TableCell element) {
		if (roomForMore()) {
			return element;
		}
		return null;
	}

	public Optional<Table> getParent() {
		return Optional.ofNullable(parent);
	}

	void setParent(final Table parent) {
		this.parent = parent;
		if (overflow()) {
			final int columnLimit = getColumnLimit()
					.orElseThrow(() -> new AssertionError("Expected to find a header column at this point."));
			elements = elements.subList(0, columnLimit);
		}
		invalidateSerialized();
	}

	Alignment getAlignment(final int columnIndex, final Alignment override) {
		return getParent().map(parent -> parent.getAlignment(columnIndex, override)).orElse(override);
	}

	@Override
	public List<String> serializeLines(final MarkdownSerializationOptions options)
			throws MarkdownSerializationException {
		final TableMetrics metrics;
		if (options instanceof Table.RowOptions row) {
			metrics = row.metrics;
		} else if (parent == null) {
			metrics = new TableMetrics(new HashMap<>());
			metrics.measure(this, options);
		} else {
			metrics = parent.getTableMetrics(options);
		}
		return List.of(format(options, metrics));
	}

	String format(final MarkdownSerializationOptions options, final TableMetrics metrics)
			throws MarkdownSerializationException {
		final Map<Integer, Integer> columnWidths = metrics.getColumnWidths();
		final StringBuilder sb = new StringBuilder();
		for (int columnIndex = 0; columnIndex < columnWidths.size(); columnIndex++) {
			sb.append(SEPARATOR);
			String value;
			if (columnIndex >= elements.size()) {
				// blank cell
				value = "";
			} else {
				final TableCell cell = elements.get(columnIndex);
				value = WHITESPACE + metrics.value(cell, options) + WHITESPACE;
			}
			final int targetWidth = columnWidths.get(columnIndex) + 2;
			final Alignment alignment = getAlignment(columnIndex, options.getDefaultTableCellAlignment());
			// Add 2 for WHITESPACE
			value = Strings.fillUpAligned(value, WHITESPACE, targetWidth, alignment);
			sb.append(value);
		}
		sb.append(SEPARATOR);

		return sb.toString();
	}

	public TableCell getCell(final int index) {
		return elements.get(index);
	}

}
