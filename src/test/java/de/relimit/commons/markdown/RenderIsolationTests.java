package de.relimit.commons.markdown;

import static de.relimit.commons.markdown.util.MD.paragraph;
import static de.relimit.commons.markdown.util.MD.row;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import de.relimit.commons.markdown.blockelement.table.Table;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.configuration.OptionsBuilder;
import de.relimit.commons.markdown.converter.Escaper;
import de.relimit.commons.markdown.document.Document;

class RenderIsolationTests {

	@Test
	void repeatedRendersUseCurrentOptionsAndRecalculateWidths() throws MarkdownSerializationException {
		final Table table = new Table(List.of(row("Flag"), row(true)));
		final Document document = Document.start().append(table).build();
		final AtomicInteger calls = new AtomicInteger();
		final MarkdownSerializationOptions options = new OptionsBuilder().lineSeparator("\n")
				.stringifier(Boolean.class, (element, value) -> {
					calls.incrementAndGet();
					return "definitely";
				}).build();

		final String original = document.serialize();
		assertEquals("| Flag       |\n| ---------- |\n| definitely |", document.serialize(options));
		assertEquals(1, calls.get());
		assertEquals(original, document.serialize());
	}

	@Test
	void changingOptionsDoesNotRequireInvalidatingTheDocument() throws MarkdownSerializationException {
		final MarkdownSerializationOptions options = new MarkdownSerializationOptions();
		final MarkdownSerializable text = paragraph("a|b");
		assertEquals("a\\|b", text.getSerialized(options));
		options.setEscaper(Escaper.ALLOW_MARKDOWN);
		assertEquals("a|b", text.getSerialized(options));
	}

}
