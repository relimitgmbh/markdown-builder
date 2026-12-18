package de.relimit.commons.markdown;

import static de.relimit.commons.markdown.util.MD.bold;
import static de.relimit.commons.markdown.util.MD.cell;
import static de.relimit.commons.markdown.util.MD.code;
import static de.relimit.commons.markdown.util.MD.italic;
import static de.relimit.commons.markdown.util.MD.paragraph;
import static de.relimit.commons.markdown.util.MD.row;
import static de.relimit.commons.markdown.util.MD.txt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import de.relimit.commons.markdown.blockelement.paragraph.Paragraph;
import de.relimit.commons.markdown.blockelement.table.TableCell;
import de.relimit.commons.markdown.blockelement.table.TableRow;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.configuration.OptionsBuilder;
import de.relimit.commons.markdown.converter.Escaper;
import de.relimit.commons.markdown.document.Document;
import de.relimit.commons.markdown.span.SpanElement;

class MDTests {

	@Test
	void paragraphSerializesEachArgumentWithTheSelectedStringifier() throws MarkdownSerializationException {
		final MarkdownSerializationOptions options = new OptionsBuilder()
				.stringifier(Boolean.class, (element, value) -> value ? "yes" : "no").build();
		final Object[] values = {
				"Ready: ", true, " after ", 3, " attempts"
		};
		assertEquals("Ready: yes after 3 attempts", paragraph(values).serialize(options));
		assertEquals("hello", paragraph("hello").serialize());
		assertEquals("", paragraph(new Object[0]).serialize());
	}

	@Test
	void paragraphKeepsSpansInOrderAlongsidePlainValues() throws MarkdownSerializationException {
		final SpanElement status = bold("ready");
		final Paragraph paragraph = paragraph("Job ", 7, " is ", status);
		assertSame(status, paragraph.getElements().get(3));
		assertEquals("Job 7 is **ready**", paragraph.serialize());
	}

	@Test
	void rowKeepsCellsAndWrapsSpansAndPlainValues() throws MarkdownSerializationException {
		final TableCell name = cell("Ada");
		final SpanElement status = italic("ready");
		final TableRow row = row(name, status, 7);
		assertSame(name, row.getCell(0));
		assertSame(status, row.getCell(1).getElements().getFirst());
		assertEquals("| Ada | _ready_ | 7 |", row.serialize());
	}

	@Test
	void tableAcceptsMixedHeaders() throws MarkdownSerializationException {
		final Document document = Document.start()
				.table(value -> row(value, 1, 2), List.of("Ada"), cell("Name"), bold("A"), "B").build();
		assertEquals("| Name | **A** | B |", document.serialize().lines().findFirst().orElseThrow());
	}

	@Test
	void incompatibleMarkdownIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> paragraph("text", cell("nested")));
		assertThrows(IllegalArgumentException.class, () -> row("text", paragraph("nested")));
		assertThrows(IllegalArgumentException.class, () -> txt(bold("nested")));
	}

	@Test
	void plainTextEscapesPipesWithoutEscapingTableSeparators() throws MarkdownSerializationException {
		assertEquals("a\\|b\\|c", txt("a|b|c").serialize());
		assertEquals("| a\\|b | c |", row("a|b", "c").serialize());
		final MarkdownSerializationOptions raw = new OptionsBuilder().defaultEscaper(Escaper.ALLOW_MARKDOWN).build();
		assertEquals("a|b", txt("a|b").serialize(raw));
		assertEquals("``` a|b ```", code("a|b").serialize());
	}

}
