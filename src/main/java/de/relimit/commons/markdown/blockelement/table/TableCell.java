package de.relimit.commons.markdown.blockelement.table;

import java.util.List;

import de.relimit.commons.markdown.Fences;
import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.format.MarkdownFeature;
import de.relimit.commons.markdown.span.SpanElement;
import de.relimit.commons.markdown.span.SpanElementNode;

public class TableCell extends SpanElementNode {

	public static final String DEFAULT_TABLE_CELL_LINE_SEPARATOR = "<br />";

	public TableCell() {
	}

	public TableCell(final SpanElement element) {
		super(element);
	}

	public TableCell(final SpanElement... elements) {
		super(elements);
	}

	public TableCell(final Object... stringifyable) {
		super(stringifyable);
	}

	@Override
	public Fences getFences(final MarkdownSerializationOptions options) {
		return Fences.none();
	}

	/**
	 * Table cells cannot contain line breaks. The library still splits the span
	 * elements at line breaks to stay consistent. If the lines are merged, we
	 * need to insert the configured table cell line break character (&lt;br
	 * /&gt; by default) instead of a real line break
	 * (<code>System.lineSeparator()</code> by default).
	 */
	@Override
	public String serialize(final MarkdownSerializationOptions options) throws MarkdownSerializationException {
		final List<String> lines = serializeLines(options.forTableCell());
		String separator = options.getTableCellLineSeparator();
		if (lines.size() > 1 && DEFAULT_TABLE_CELL_LINE_SEPARATOR.equals(separator) && !options.allowsInlineHtml()
				&& options.useFallback(MarkdownFeature.INLINE_HTML, "a space between table cell lines")) {
			separator = " ";
		}
		return String.join(separator, lines);
	}

	/**
	 * Table cells cannot contain line breaks. The library still splits the span
	 * elements at line breaks to stay consistent. If the lines are merged, we
	 * need to suppress the end of line double spaces that would normally be
	 * inserted.
	 */
	@Override
	protected String getEndOfLineCharacters() {
		return "";
	}

}
