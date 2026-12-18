package de.relimit.commons.markdown.blockelement.table;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.Node;
import de.relimit.commons.markdown.blockelement.BlockElement;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.format.MarkdownFeature;
import de.relimit.commons.markdown.format.TargetFormat;
import de.relimit.commons.markdown.format.TargetFormats;
import de.relimit.commons.markdown.util.Args;
import de.relimit.commons.markdown.util.Strings;

public class Table extends Node<TableRow> implements BlockElement {

	public static final int DEFAULT_MINIMUM_COLUMN_WIDTH = 3;

	public static final Alignment DEFAULT_ALIGNMENT = Alignment.NEUTRAL;

	private Alignment defaultAlignment;

	private final Map<Integer, Alignment> alignments;

	private boolean firstRowIsHeader;

	private int minimumColumnWidth = DEFAULT_MINIMUM_COLUMN_WIDTH;

	/** Carry one measured layout through the public row serialization hook. */
	static final class RowOptions extends MarkdownSerializationOptions {
		final TableMetrics metrics;

		RowOptions(final MarkdownSerializationOptions options, final TableMetrics metrics) {
			super(options);
			this.metrics = metrics;
		}
	}

	public static class TableMetrics {

		private final Map<Integer, Integer> columnWidths;

		// Measure and emit exactly the same text, even with a stateful stringifier.
		private final Map<TableCell, String> values = new IdentityHashMap<>();

		String value(final TableCell cell, final MarkdownSerializationOptions options)
				throws MarkdownSerializationException {
			if (!values.containsKey(cell)) {
				values.put(cell, cell.serialize(options));
			}
			return values.get(cell);
		}

		void measure(final TableRow row, final MarkdownSerializationOptions options)
				throws MarkdownSerializationException {
			int index = 0;
			for (final TableCell cell : row.getElements()) {
				columnWidths.merge(index++, value(cell, options).length(), Integer::max);
			}
		}

		public TableMetrics(final Map<Integer, Integer> columnWidths) {
			this.columnWidths = columnWidths;
		}

		public Map<Integer, Integer> getColumnWidths() {
			return columnWidths;
		}

	}

	public Table() {
		this.alignments = new HashMap<>();
		firstRowIsHeader = true;
	}

	public Table(final List<TableRow> rows) {
		this();
		rows.forEach(this::append);
	}

	public Table(final List<TableRow> rows, final Alignment... alignments) {
		this(rows);
		int index = 0;
		for (final Alignment alignment : alignments) {
			this.alignments.put(index, alignment);
			index++;
		}
	}

	TableMetrics getTableMetrics(final MarkdownSerializationOptions options) throws MarkdownSerializationException {
		final TableMetrics metrics = new TableMetrics(new HashMap<>());
		for (final TableRow row : elements) {
			metrics.measure(row, options);
		}
		if (options.getTargetFormat() != TargetFormats.DEFAULT) {
			final int minimum = Math.max(1, minimumColumnWidth);
			metrics.getColumnWidths().replaceAll((column, width) -> Math.max(width, minimum));
		}
		return metrics;
	}

	@Override
	public List<String> serializeLines(final MarkdownSerializationOptions options)
			throws MarkdownSerializationException {
		if (elements.isEmpty()) {
			return new ArrayList<>();
		}
		final TargetFormat target = options.getTargetFormat();
		if (!target.supports(MarkdownFeature.TABLES) && options.useFallback(MarkdownFeature.TABLES, "a list of rows")) {
			return asList(options);
		}
		final TableMetrics metrics = getTableMetrics(options);
		final List<String> lines = new ArrayList<>();
		final boolean addHeader = !firstRowIsHeader && !target.supports(MarkdownFeature.HEADERLESS_TABLES)
				&& options.useFallback(MarkdownFeature.HEADERLESS_TABLES, "an empty header row");
		if (addHeader) {
			lines.add(new TableRow().format(options, metrics));
		}
		final RowOptions rowOptions = new RowOptions(options, metrics);
		if (!firstRowIsHeader) {
			lines.add(generateHeaderSeparator(rowOptions));
		}
		for (int index = 0; index < elements.size(); index++) {
			lines.addAll(elements.get(index).serializeLines(rowOptions));
			if (index == 0 && firstRowIsHeader) {
				lines.add(generateHeaderSeparator(rowOptions));
			}
		}
		return lines;
	}

	private List<String> asList(final MarkdownSerializationOptions options) throws MarkdownSerializationException {
		final List<String> lines = new ArrayList<>();
		for (final TableRow row : elements) {
			final List<String> values = new ArrayList<>();
			for (final TableCell cell : row.getElements()) {
				values.add(String.join(" ", cell.serializeLines(options)));
			}
			final String content = String.join(" / ", values);
			lines.add(firstRowIsHeader && lines.isEmpty() ? "- **" + content + "**" : "- " + content);
		}
		return lines;
	}

	public String generateHeaderSeparator(final MarkdownSerializationOptions options)
			throws MarkdownSerializationException {
		return generateHeaderSeparator(options,
				options instanceof RowOptions row ? row.metrics : getTableMetrics(options));
	}

	private String generateHeaderSeparator(final MarkdownSerializationOptions options, final TableMetrics metrics) {
		final Map<Integer, Integer> columnWidths = metrics.getColumnWidths();

		final StringBuilder sb = new StringBuilder();
		for (int columnIndex = 0; columnIndex < columnWidths.size(); columnIndex++) {
			sb.append(TableRow.SEPARATOR);

			final String separator = Strings.fill(columnWidths.get(columnIndex), "-");

			final Alignment alignment = getAlignment(columnIndex, options.getDefaultTableCellAlignment());
			switch (alignment) {
			case RIGHT:
				sb.append(TableRow.WHITESPACE + separator + ":");
				break;
			case CENTER:
				sb.append(":" + separator + ":");
				break;
			case LEFT:
				sb.append(":" + separator + TableRow.WHITESPACE);
				break;
			case NEUTRAL:
				/*
				 * Leave out any alignment indicator. This might make a table
				 * more compatible across markout engines and usually defaults
				 * to left alignment.
				 */
				sb.append(TableRow.WHITESPACE + separator + TableRow.WHITESPACE);
				break;
			default:
				throw Alignment.illegalAlignment(alignment);
			}

			if (columnIndex == columnWidths.size() - 1) {
				sb.append(TableRow.SEPARATOR);
			}
		}
		return sb.toString();
	}

	public Alignment getAlignment(final int columnIndex) {
		return getAlignment(columnIndex, DEFAULT_ALIGNMENT);
	}

	protected Alignment getAlignment(final int columnIndex, final Alignment fallback) {
		return alignments.getOrDefault(columnIndex, getDefaultAlignment(fallback));
	}

	public List<TableRow> getRows() {
		return elements;
	}

	public Map<Integer, Alignment> getAlignments() {
		return alignments;
	}

	public void setAlignment(final int index, final Alignment alignment) {
		if (index < 0) {
			throw new IllegalArgumentException("Index cannot be negative.");
		}
		this.alignments.put(index, Args.notNull(alignment, "Alignment"));
		invalidateSerialized();
	}

	public boolean isFirstRowHeader() {
		return firstRowIsHeader;
	}

	public void useFirstRowAsHeader(final boolean firstRowIsHeader) {
		this.firstRowIsHeader = firstRowIsHeader;
		invalidateSerialized();
	}

	public int getMinimumColumnWidth() {
		return minimumColumnWidth;
	}

	public void setMinimumColumnWidth(final int minimumColumnWidth) {
		this.minimumColumnWidth = minimumColumnWidth;
		invalidateSerialized();
	}

	public Alignment getDefaultAlignment() {
		return getDefaultAlignment(DEFAULT_ALIGNMENT);
	}

	protected Alignment getDefaultAlignment(final Alignment fallback) {
		return defaultAlignment != null ? defaultAlignment : fallback;
	}

	public void setDefaultAlignment(final Alignment defaultAlignment) {
		this.defaultAlignment = Args.notNull(defaultAlignment, "Default alignment");
		invalidateSerialized();
	}

	@Override
	protected TableRow gateKeep(final TableRow element) {
		element.setParent(this);
		return element;
	}

	Optional<TableRow> getHeaderRow() {
		if (!firstRowIsHeader || elements.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(elements.get(0));
	}

}
