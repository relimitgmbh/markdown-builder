package de.relimit.commons.markdown;

import static de.relimit.commons.markdown.format.TargetFormats.COMMONMARK;
import static de.relimit.commons.markdown.format.TargetFormats.GFM;
import static de.relimit.commons.markdown.util.MD.bold;
import static de.relimit.commons.markdown.util.MD.code;
import static de.relimit.commons.markdown.util.MD.codeBlock;
import static de.relimit.commons.markdown.util.MD.italic;
import static de.relimit.commons.markdown.util.MD.link;
import static de.relimit.commons.markdown.util.MD.paragraph;
import static de.relimit.commons.markdown.util.MD.row;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.junit.jupiter.api.Test;

import de.relimit.commons.markdown.blockelement.table.Table;
import de.relimit.commons.markdown.blockelement.table.TableBuilder;
import de.relimit.commons.markdown.format.MarkdownFeature;
import de.relimit.commons.markdown.format.RenderingResult;

class MarkdownParserTests {

	private static String html(final String markdown, final Extension... extensions) {
		final Parser parser = Parser.builder().extensions(List.of(extensions)).build();
		return HtmlRenderer.builder().extensions(List.of(extensions)).build().render(parser.parse(markdown));
	}

	@Test
	void codeDelimitersOutgrowTheirContent() throws MarkdownSerializationException {
		assertEquals("<pre><code>before\n```\nafter\n</code></pre>\n",
				html(codeBlock("before\n```\nafter").serialize(COMMONMARK)));
		assertEquals("<p><code>x```y</code></p>\n", html(code("x```y").serialize(COMMONMARK)));
		assertEquals("<p><code>`edge`</code></p>\n", html(code("`edge`").serialize(COMMONMARK)));
	}

	@Test
	void plainTextDoesNotTurnIntoQuotesTagsOrEntities() throws MarkdownSerializationException {
		assertEquals("<p>&gt; &lt;em&gt;literal&lt;/em&gt; &amp;copy;</p>\n",
				html(paragraph("> <em>literal</em> &copy;").serialize(COMMONMARK)));
	}

	@Test
	void preservesIntrawordEmphasisAndFormattedLinkLabels() throws MarkdownSerializationException {
		assertEquals("<p>a<em>b</em>c</p>\n", html(paragraph("a", italic("b"), "c").serialize(COMMONMARK)));
		assertEquals("<p><a href=\"https://example.org/a%20b\"><strong>click</strong></a></p>\n",
				html(link("https://example.org/a b", bold("click")).serialize(COMMONMARK)));
	}

	@Test
	void escapingCodePipesDependsOnCellContext() throws MarkdownSerializationException {
		final var command = code("a|b");
		final Table table = new Table(List.of(row("Command", "Result"), row(command, "ok")));
		final String output = html(table.serialize(GFM), TablesExtension.create());
		assertTrue(output.contains("<td><code>a|b</code></td>"), output);
		assertTrue(output.contains("<td>ok</td>"), output);
		assertEquals("<p><code>a|b</code></p>\n", html(command.serialize(GFM)));
	}

	@Test
	void missingHeadersKeepEveryDataRow() throws MarkdownSerializationException {
		final Table table = new TableBuilder<Void>().firstRowisHeader(false).append(row("A", "B")).append(row("C", "D"))
				.build();
		final RenderingResult result = table.render(GFM);
		assertEquals(MarkdownFeature.HEADERLESS_TABLES, result.warnings().getFirst().feature());
		final String output = html(result.markdown(), TablesExtension.create());
		assertTrue(output.contains("<td>A</td>"), output);
		assertTrue(output.contains("<td>D</td>"), output);
		assertEquals("<ul>\n<li>A / B</li>\n<li>C / D</li>\n</ul>\n", html(table.serialize(COMMONMARK)));
	}
}
