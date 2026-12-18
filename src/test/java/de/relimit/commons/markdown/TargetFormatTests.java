package de.relimit.commons.markdown;

import static de.relimit.commons.markdown.format.TargetFormats.COMMONMARK;
import static de.relimit.commons.markdown.format.TargetFormats.DEFAULT;
import static de.relimit.commons.markdown.format.TargetFormats.GFM;
import static de.relimit.commons.markdown.format.TargetFormats.GITHUB;
import static de.relimit.commons.markdown.util.MD.admonition;
import static de.relimit.commons.markdown.util.MD.bold;
import static de.relimit.commons.markdown.util.MD.code;
import static de.relimit.commons.markdown.util.MD.inserted;
import static de.relimit.commons.markdown.util.MD.marked;
import static de.relimit.commons.markdown.util.MD.paragraph;
import static de.relimit.commons.markdown.util.MD.row;
import static de.relimit.commons.markdown.util.MD.startAdmonition;
import static de.relimit.commons.markdown.util.MD.strikethrough;
import static de.relimit.commons.markdown.util.MD.subscript;
import static de.relimit.commons.markdown.util.MD.superscript;
import static de.relimit.commons.markdown.util.MD.title;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import de.relimit.commons.markdown.blockelement.admonition.DefaultType;
import de.relimit.commons.markdown.blockelement.admonition.Expansion;
import de.relimit.commons.markdown.blockelement.quotes.Blockquotes;
import de.relimit.commons.markdown.blockelement.table.Table;
import de.relimit.commons.markdown.blockelement.table.TableCell;
import de.relimit.commons.markdown.blockelement.table.TableRow;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.configuration.OptionsBuilder;
import de.relimit.commons.markdown.converter.Escaper;
import de.relimit.commons.markdown.document.Document;
import de.relimit.commons.markdown.format.MarkdownFeature;
import de.relimit.commons.markdown.format.MkDocsFormat;
import de.relimit.commons.markdown.format.RenderingResult;
import de.relimit.commons.markdown.format.TargetFormat;
import de.relimit.commons.markdown.format.UnsupportedFeaturePolicy;
import de.relimit.commons.markdown.span.emphasis.Emphasis;
import de.relimit.commons.markdown.span.emphasis.Emphasis.Type;

class TargetFormatTests {
	private static final MkDocsFormat MATERIAL = MkDocsFormat.builder().admonitions().details().superFences()
			.taskLists().tilde().caret().mark().build();

	@Test
	void sameDocumentCanBeRenderedInAnyOrder() throws MarkdownSerializationException {
		final Document document = Document.start().append(paragraph("H", subscript(2), "O"))
				.append(admonition("Title", "Body"))
				.append(new Table(List.of(row("Name", "Value"), row("Test", code("a|b"))))).build();
		final String legacy = document.serialize();
		final String github = document.serialize(GITHUB);
		final String common = document.serialize(COMMONMARK);
		final String mkdocs = document.serialize(MATERIAL);
		assertTrue(github.contains("H<sub>2</sub>O"));
		assertTrue(github.contains("> [!NOTE]"));
		assertTrue(github.contains("a\\|b"));
		assertTrue(common.contains("- **Name / Value**"));
		assertTrue(common.contains("> **Note — Title**"));
		assertTrue(mkdocs.contains("H~2~O"));
		assertTrue(mkdocs.contains("!!! note \"Title\""));
		assertTrue(mkdocs.contains("a|b"));
		assertEquals(mkdocs, document.serialize(MATERIAL));
		assertEquals(common, document.serialize(COMMONMARK));
		assertEquals(github, document.serialize(GITHUB));
		assertEquals(legacy, document.serialize(DEFAULT));
		assertEquals(legacy, document.serialize());
	}

	@Test
	void unsupportedFeaturesCanFailFallBackOrPassThrough() throws MarkdownSerializationException {
		final MarkdownSerializable content = paragraph("Was ", strikethrough("old"));
		final MarkdownSerializationOptions options = new OptionsBuilder().targetFormat(COMMONMARK).build();
		final RenderingResult result = content.render(options);
		assertEquals("Was (deleted: old)", result.markdown());
		assertEquals(1, result.warnings().size());
		assertEquals(MarkdownFeature.STRIKETHROUGH, result.warnings().getFirst().feature());
		assertEquals(result, content.render(options));
		assertTrue(content.render(GFM).warnings().isEmpty());

		options.setUnsupportedFeaturePolicy(UnsupportedFeaturePolicy.STRICT);
		final MarkdownSerializationException error = assertThrows(MarkdownSerializationException.class,
				() -> content.serialize(options));
		assertTrue(error.getMessage().contains("STRIKETHROUGH"));
		options.setUnsupportedFeaturePolicy(UnsupportedFeaturePolicy.PASSTHROUGH);
		assertEquals("Was ~~old~~", content.serialize(options));
		assertEquals(1, content.render(options).warnings().size());
	}

	@Test
	void targetSelectionPreservesCustomOptionsAndDoesNotMutateDefaults() throws MarkdownSerializationException {
		final MarkdownSerializationOptions options = new OptionsBuilder().lineSeparator("\r\n")
				.stringifier(Boolean.class, (e, value) -> value ? "yes" : "no").defaultEscaper(Escaper.ALLOW_MARKDOWN)
				.build();
		final Document document = Document.start().defaultOptions(options).paragraph(true).paragraph("*literal markup*")
				.build();
		assertEquals("yes\r\n\r\n*literal markup*", document.serialize(GITHUB));
		assertSame(DEFAULT, options.getTargetFormat());
		assertEquals("yes\r\n\r\n*literal markup*", document.serialize());
	}

	@Test
	void githubSupportsFiveAlertTypesAtTopLevelOnly() throws MarkdownSerializationException {
		for (final String qualifier : List.of("note", "tip", "important", "warning", "caution")) {
			final MarkdownSerializable alert = startAdmonition(title("Deploy")).type(() -> qualifier)
					.paragraph("Check logs").build();
			assertTrue(alert.serialize(GITHUB).startsWith("> [!" + qualifier.toUpperCase(java.util.Locale.ROOT) + "]"));
			assertTrue(alert.render(GITHUB).warnings().isEmpty());
		}
		final MarkdownSerializable note = startAdmonition(title("Deploy")).type(DefaultType.WARNING)
				.paragraph("Check logs").build();
		assertEquals(String.join(System.lineSeparator(), "> [!WARNING]", "> **Deploy**", ">", "> Check logs"),
				note.serialize(GITHUB));
		assertFalse(note.serialize(GFM).contains("[!WARNING]"));
		final RenderingResult nested = new Blockquotes(admonition("Title", "Body")).render(GITHUB);
		assertFalse(nested.markdown().contains("[!NOTE]"));
		assertEquals(MarkdownFeature.ADMONITIONS, nested.warnings().getFirst().feature());
		final RenderingResult custom = startAdmonition(title("Advice")).type(DefaultType.QUESTION).paragraph("What now")
				.build().render(GITHUB);
		assertTrue(custom.markdown().contains("Question — Advice"));
		assertEquals(1, custom.warnings().size());
	}

	@Test
	void mkDocsFeaturesAreIndependentAndProfilesAreImmutable() throws MarkdownSerializationException {
		final MkDocsFormat.Builder builder = MkDocsFormat.builder().admonitions();
		final MkDocsFormat fixed = builder.build();
		final MkDocsFormat collapsible = builder.details().build();
		final MarkdownSerializable note = startAdmonition(title("Title")).expansion(Expansion.EXPANDED)
				.paragraph("Body").build();
		assertTrue(note.serialize(collapsible).startsWith("???+ note"));
		assertTrue(note.serialize(fixed).startsWith("!!! note"));
		assertEquals(MarkdownFeature.COLLAPSIBLE_ADMONITIONS, note.render(fixed).warnings().getFirst().feature());
		assertEquals("^^new^^ ==mark== ~sub~ ^sup^ ~~gone~~", paragraph(inserted("new"), " ", marked("mark"), " ",
				subscript("sub"), " ", superscript("sup"), " ", strikethrough("gone")).serialize(MATERIAL));
		assertEquals("**important**", marked("important").serialize(fixed));
	}

	@Test
	void taskStateSurvivesFallback() throws MarkdownSerializationException {
		final Document tasks = Document.start().startTaskList().item("Done", true).item("Next", false).end().build();
		assertEquals("- [x] Done" + System.lineSeparator() + "- [ ] Next", tasks.serialize(GFM));
		assertEquals(tasks.serialize(GFM), tasks.serialize(MATERIAL));
		assertEquals("- Done: Done" + System.lineSeparator() + "- Pending: Next", tasks.serialize(COMMONMARK));
	}

	@Test
	void disablingGeneratedHtmlPreservesContentAndReportsLosses() throws MarkdownSerializationException {
		final MarkdownSerializationOptions options = new OptionsBuilder().targetFormat(GITHUB).inlineHtml(false)
				.build();
		final RenderingResult result = new Table(List.of(row("Label"), row("two\nlines"), row(superscript(2))))
				.render(options);
		assertFalse(result.markdown().contains("<"));
		assertTrue(result.markdown().contains("two lines"));
		assertTrue(result.markdown().contains("(sup: 2)"));
		assertEquals(2, result.warnings().size());
	}

	@Test
	void customTargetsCanSupplyTheirOwnDelimiters() throws MarkdownSerializationException {
		final TargetFormat custom = new TargetFormat() {
			@Override
			public String getName() {
				return "Custom";
			}

			@Override
			public boolean supports(final MarkdownFeature feature) {
				return feature == MarkdownFeature.MARKED;
			}

			@Override
			public Fences emphasisFences(final Type type) {
				return type == Type.MARKED ? Fences.between("<mark>", "</mark>")
						: TargetFormat.super.emphasisFences(type);
			}
		};
		assertEquals("<mark>test</mark>", marked("test").serialize(custom));
	}

	@Test
	void mkDocsPreservesMultiwordScriptsAndNestedEmphasis() throws MarkdownSerializationException {
		assertEquals("~two\\ words~ ^two\\ words^",
				paragraph(subscript("two words"), " ", superscript("two words")).serialize(MATERIAL));
		assertEquals("_a **b** c_", new Emphasis(Type.ITALIC, "a ", bold("b"), " c").serialize(MATERIAL));
	}

	@Test
	void mkDocsNeedsSuperFencesForNestedCode() throws MarkdownSerializationException {
		final MarkdownSerializable note = startAdmonition(title("Example")).codeBlock("example").build();
		final RenderingResult simple = note.render(MkDocsFormat.builder().admonitions().build());
		assertTrue(simple.markdown().contains("        example"));
		assertEquals(MarkdownFeature.SUPER_FENCES, simple.warnings().getFirst().feature());
		assertTrue(note.render(MATERIAL).warnings().isEmpty());
	}

	@Test
	void allSamplesRenderAcrossTargetsWithoutChangingTheOriginal() throws Exception {
		final Samples samples = new Samples();
		for (final var method : Readme.sampleMethods()) {
			final MarkdownSerializable sample = (MarkdownSerializable) method.invoke(samples);
			final String original = sample.serialize();
			for (final TargetFormat target : List.of(COMMONMARK, GFM, GITHUB, MATERIAL)) {
				assertEquals(sample.serialize(target), sample.render(target).markdown(), method.getName());
			}
			assertEquals(original, sample.serialize(), method.getName());
		}
	}

	@Test
	void explicitHtmlSettingAlsoAppliesToPassthrough() throws MarkdownSerializationException {
		final Table table = new Table(List.of(row("Label"), row("two\nlines")));
		final MarkdownSerializationOptions options = new OptionsBuilder().targetFormat(GITHUB).inlineHtml(false)
				.unsupportedFeaturePolicy(UnsupportedFeaturePolicy.PASSTHROUGH).build();
		final RenderingResult result = table.render(options);
		assertTrue(result.markdown().contains("two lines"));
		assertEquals(MarkdownFeature.INLINE_HTML, result.warnings().getFirst().feature());
		options.setUnsupportedFeaturePolicy(UnsupportedFeaturePolicy.STRICT);
		assertThrows(MarkdownSerializationException.class, () -> table.serialize(options));
		assertTrue(table.serialize(GITHUB).contains("two<br />lines"));
	}

	@Test
	void customRowKeepsItsSerializationHookAndHeaderPosition() throws MarkdownSerializationException {
		final TableRow header = new TableRow() {
			@Override
			public List<String> serializeLines(final MarkdownSerializationOptions options)
					throws MarkdownSerializationException {
				return List.of("<!-- Caption -->", super.serializeLines(options).getFirst());
			}
		};
		header.append(new TableCell("Flag"));
		final Table table = new Table(List.of(header, row("yes")));
		assertEquals(List.of("<!-- Caption -->", "| Flag |", "| ---- |", "| yes  |"),
				table.serialize(GFM).lines().toList());
	}
}
