package de.relimit.commons.markdown;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import de.relimit.commons.markdown.blockelement.BlockElement;
import de.relimit.commons.markdown.blockelement.codeblock.Language;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;
import de.relimit.commons.markdown.configuration.OptionsBuilder;
import de.relimit.commons.markdown.converter.Escaper;
import de.relimit.commons.markdown.document.Document;
import de.relimit.commons.markdown.document.DocumentBuilder;
import de.relimit.commons.markdown.format.MkDocsFormat;
import de.relimit.commons.markdown.format.TargetFormat;
import de.relimit.commons.markdown.format.TargetFormats;
import de.relimit.commons.markdown.span.SpanElement;
import de.relimit.commons.markdown.util.MD;

public class Readme {

	public static final String README_FILE_NAME = "README.md";

	public static final String AT = "@";

	public static final MarkdownSerializationOptions ALLOW_MARKDOWN = new OptionsBuilder()
			.targetFormat(TargetFormats.GITHUB).defaultEscaper(Escaper.ALLOW_MARKDOWN).build();

	public static List<Method> sampleMethods() {
		return Arrays.stream(Samples.class.getDeclaredMethods())
				// Only methods that are marked as Sample methods
				.filter(m -> m.getAnnotation(Sample.class) != null)
				/**
				 * By definition "sample" methods have no parameters and return
				 * a MarkdownSerilizable. Skip all methods that do not meet
				 * those criteria.
				 */
				.filter(m -> {
					// Only no-arg methods
					if (m.getParameterCount() > 0) {
						return false;
					}
					// Only BlockElements or SpanElements
					if (BlockElement.class.isAssignableFrom(m.getReturnType())) {
						return true;
					}
					if (SpanElement.class.isAssignableFrom(m.getReturnType())) {
						return true;
					}
					return false;
				})
				// Sort by order defined by annotation
				.sorted(Comparator.comparingInt(m -> m.getAnnotation(Sample.class).order()))
				// Capture the sorted list of methods.
				.collect(Collectors.toList());
	}

	/**
	 * A poor man's source code parser that extracts all methods annotated
	 * with @Sample from the Samples.java source file and returns them as a Map.
	 * The key of the map is the key defined in the annotation.
	 *
	 * @see Samples
	 *
	 * @return
	 * @throws IOException
	 */
	private static Map<String, List<String>> parseSourceFile(final Class<?> clazz) throws IOException {
		/*
		 * Attempts to get the source file of the Samples class. Should also
		 * work on Windows but untested. The package path is created from the
		 * full class name and therefore ends with the classes' name.
		 * getParent() removes this unwanted path segment.
		 */
		final Path packagePath = Path.of(clazz.getName().replace('.', File.separatorChar)).getParent();
		final Path path = Path.of("src", "test", "java").resolve(packagePath).resolve(clazz.getSimpleName() + ".java");

		final BufferedReader in = new BufferedReader(new FileReader(path.toFile()));
		final Map<String, List<String>> sources = new HashMap<>();
		List<String> methodSource = null;
		int indent = -1;
		String line = in.readLine();
		/*
		 * Look at each line of code but stop right before the closing brackets
		 * of the class.
		 */
		while (line != null && !line.startsWith("}")) {
			if (line.contains(AT + Sample.class.getSimpleName())) {
				if (indent == -1) {
					/*
					 * Remember the indentation of the first annotation found so
					 * we can remove it from every line thereafter.
					 */
					indent = line.indexOf(AT);
				}
				final StringBuilder sb = new StringBuilder();
				sb.append(line);
				while (!line.contains(")")) {
					line = in.readLine();
					sb.append(line);
				}
				final String s = sb.toString();
				final Properties properties = parseAnnotation(s);
				final String heading = properties.getProperty(Sample.KEY);
				if (sources.containsKey(heading)) {
					in.close();
					throw new IllegalStateException("Two or more methods annotated with @"
							+ Sample.class.getSimpleName() + " share the same key. The key must be unique.");
				}
				/*
				 * Start collecting the source code lines of the new method we
				 * just found.
				 */
				methodSource = new ArrayList<>();
				sources.put(heading, methodSource);
			} else if (line.contains(AT)) {
				/*
				 * Skip further annotations. Currently not relevant but just in
				 * case.
				 */
			} else {
				/* Ignore blank lines and all lines before the first method. */
				if (!line.isBlank() && methodSource != null) {
					methodSource.add(line.substring(indent));
				}
			}
			line = in.readLine();
		}
		in.close();
		return sources;
	}

	/**
	 * Parses a string in the form 'abc(key="value",key="value")'.
	 *
	 * @param s
	 * @return
	 */
	private static Properties parseAnnotation(String s) {
		s = s.substring(s.indexOf("(") + 1);
		s = s.substring(0, s.indexOf(")"));
		s = s.trim();

		final Pattern p = Pattern.compile("(\\w+)\\s*=\\s*(\\\"[^\\\"]*\\\"|'[^']*')");
		final Matcher m = p.matcher(s);
		final Properties properties = new Properties();
		while (m.find()) {
			final String key = m.group(1);
			String value = m.group(2);
			value = value.substring(1, value.length() - 1);
			properties.put(key, value);
		}

		return properties;
	}

	private static void addTargetFormats(final DocumentBuilder b) throws MarkdownSerializationException {
		b.heading("Target formats");
		b.paragraph("Build one document and choose the Markdown dialect when you serialise it. "
				+ "`serialize()` uses the document's defaults. The initial target, `TargetFormats.DEFAULT`, "
				+ "keeps the original mix of Markdown extensions used in the examples below. "
				+ "Passing a target preserves your stringifiers, escapers and line endings for that call.");
		b.codeBlock("""
			import de.relimit.commons.markdown.document.Document;
			import de.relimit.commons.markdown.format.MkDocsFormat;
			import de.relimit.commons.markdown.format.TargetFormats;
			import de.relimit.commons.markdown.util.MD;

			// Inside a method that handles MarkdownSerializationException
			var formula = MD.paragraph(MD.strikethrough("HO"), " H", MD.subscript(2), "O");
			var document = Document.start().append(MD.admonition(MD.title("Water"), formula)).build();
			var mkdocs = MkDocsFormat.builder().admonitions().tilde().build();

			String commonMark = document.serialize(TargetFormats.COMMONMARK);
			String gfm = document.serialize(TargetFormats.GFM);
			String github = document.serialize(TargetFormats.GITHUB);
			String site = document.serialize(mkdocs);
			""".strip(), Language.JAVA);

		final Document document = Document.start().append(
				MD.admonition(MD.title("Water"), MD.paragraph(MD.strikethrough("HO"), " H", MD.subscript(2), "O")))
				.build();
		final MkDocsFormat mkdocs = MkDocsFormat.builder().admonitions().tilde().build();
		for (final TargetFormat target : List.of(TargetFormats.COMMONMARK, TargetFormats.GFM, TargetFormats.GITHUB,
				mkdocs)) {
			b.paragraph("**" + target.getName() + "**");
			b.codeBlock(document.serialize(target), Language.MARKDOWN);
		}

		b.heading(2, "Choosing a target");
		b.append(new RenderedSample("""
			| Feature | CommonMark | GFM | GitHub | MkDocs |
			| --- | --- | --- | --- | --- |
			| Tables | List of rows | Pipe table | Pipe table | Pipe table |
			| Task lists | Done or Pending | Checkboxes | Checkboxes | `taskLists()` |
			| Strikethrough | Labelled text | Double tilde | Double tilde | `tilde()` |
			| Subscript | Labelled text | Labelled text | `<sub>` | `tilde()` |
			| Superscript | Labelled text | Labelled text | `<sup>` | `caret()` |
			| Insertion | Labelled text | Labelled text | Labelled text | `caret()` |
			| Highlight | Bold | Bold | Bold | `mark()` |
			| Admonitions | Labelled quote | Labelled quote | Top-level alerts | `admonitions()` |
			| Collapsible notes | Expanded | Expanded | Expanded | `details()` |
			| Nested code blocks | Fenced | Fenced | Fenced | `superFences()` or indented code |
			"""));
		b.paragraph("`GITHUB` adds platform features to GitHub Flavored Markdown (`GFM`). "
				+ "Alerts support `note`, `tip`, `important`, `warning` and `caution`. "
				+ "Nested alerts and other types become labelled blockquotes. "
				+ "For tables without a header, the pipe table targets add an empty header to keep every data row.");
		b.paragraph("Match the MkDocs builder to your site's `markdown_extensions`. It assumes tables and fenced code. "
				+ "`admonitions()` corresponds to `admonition` and `taskLists()` to `pymdownx.tasklist`. "
				+ "The remaining switches select `pymdownx.details`, `pymdownx.superfences`, `pymdownx.tilde`, "
				+ "`pymdownx.caret` and `pymdownx.mark`. Enable the corresponding extensions separately in `mkdocs.yml`.");

		b.heading(2, "Handling unsupported features");
		b.paragraph("Use `render(target)` or `render(options)` to inspect warnings alongside the Markdown. "
				+ "Each render collects its own warnings. `serialize` returns just the text.");
		b.codeBlock("""
			import de.relimit.commons.markdown.configuration.OptionsBuilder;
			import de.relimit.commons.markdown.format.UnsupportedFeaturePolicy;

			// Using the same document
			var options = new OptionsBuilder()
			        .targetFormat(TargetFormats.GITHUB)
			        .inlineHtml(false)
			        .unsupportedFeaturePolicy(UnsupportedFeaturePolicy.FALLBACK)
			        .build();
			var result = document.render(options);
			System.out.println(result.markdown());
			result.warnings().forEach(warning -> System.err.println(warning.message()));
			""".strip(), Language.JAVA);
		b.append(new RenderedSample(
				"""
					- `FALLBACK` (default) substitutes a readable alternative and records a warning. Here, `H(sub: 2)O` preserves the formula without HTML.
					- `STRICT` throws `MarkdownSerializationException` on the first unsupported feature.
					- `PASSTHROUGH` emits the original extension syntax and records a warning. The destination may interpret it differently.
					"""));
		b.paragraph("`inlineHtml(false)` controls generated tags such as `<sub>` and table line breaks. "
				+ "Custom delimiters, raw Markdown (`Escaper.ALLOW_MARKDOWN`) and custom escapers remain under your control. "
				+ "Use trusted input for these overrides. For other dialects, implement `TargetFormat` to declare "
				+ "supported features and customise escaping or emphasis delimiters.");
	}

	private static DocumentBuilder buildDocument()
			throws MarkdownSerializationException, ReflectiveOperationException, IOException {

		// Load texts from properties file

		final Properties props = new Properties();
		final ClassLoader loader = Thread.currentThread().getContextClassLoader();
		final InputStream stream = loader.getResourceAsStream(Samples.PROPERTIES_FILE);
		props.load(stream);

		final DocumentBuilder b = Document.start();

		// Chapter: Introduction
		b.heading(props.getProperty("introduction.heading"));
		b.paragraph(MessageFormat.format(props.getProperty("introduction.text"), "MIT license", "LICENSE", "README.md",
				"README.md", Readme.class.getSimpleName() + ".java",
				"src/test/java/" + Readme.class.getCanonicalName().replace(".", "/") + ".java"));

		addTargetFormats(b);

		// Chapter: Examples
		b.heading(props.getProperty("examples.heading"));

		final Samples samples = new Samples();
		final Map<String, List<String>> sources = parseSourceFile(Samples.class);
		final List<Method> methods = Readme.sampleMethods();

		for (final Method method : methods) {
			final Sample sample = method.getAnnotation(Sample.class);
			/*
			 * The key of the sample is defined by the annotation. We use it to
			 * find the source code in the source code map. It doubles up as a
			 * namespace for the resource bundle keys.
			 */
			final String key = sample.key();
			final String propertiesKey = Samples.PROPERTY_KEY_NAMESPACE + "." + key;

			final String heading = props.getProperty(propertiesKey + "." + Samples.PROPERTY_KEY_SUFFIX_HEADING);
			if (heading == null || heading.isBlank()) {
				throw new IllegalStateException(
						"Resource key " + propertiesKey + "." + Samples.PROPERTY_KEY_SUFFIX_HEADING + " not found in "
								+ Samples.PROPERTIES_FILE + " or value is empty.");
			}
			b.heading(2, heading);

			// Add an optional introductory paragraph
			final String intro = props.getProperty(propertiesKey + "." + Samples.PROPERTY_KEY_SUFFIX_INTRO);
			if (intro != null && !intro.isBlank()) {
				b.paragraph(intro);
			}

			/*
			 * Get the method's source code from the map created by the source
			 * code parser.
			 */
			final String methodCode = sources.get(key).stream().collect(Collectors.joining(System.lineSeparator()));
			b.heading(3, props.getProperty("examples.heading.code"));
			b.codeBlock(methodCode, Language.JAVA);

			// Invoke the method
			final MarkdownSerializable mds = (MarkdownSerializable) method.invoke(samples);

			/*
			 * Add the serialized markdown as a markdown code block so the
			 * reader can see the output generated by the builder pre-rendering
			 */
			final MarkdownSerializationOptions options = new MarkdownSerializationOptions(mds.getDefaultoptions());
			if (sample.escape()) {
				options.setEscaper(Escaper.ESCAPE_MARKDOWN);
			} else {
				options.setEscaper(Escaper.ALLOW_MARKDOWN);
			}
			final String markdown = mds.serialize(options);
			b.heading(3, props.getProperty("examples.heading.markdown"));
			b.codeBlock(markdown, Language.MARKDOWN);

			b.heading(3, props.getProperty("examples.heading.rendered"));
			b.append(new RenderedSample(markdown));
		}

		return b;

	}

	/**
	 * Embed the exact output above, including the sample's custom stringifiers.
	 */
	private static class RenderedSample extends MarkdownElement implements BlockElement {

		private final String markdown;

		RenderedSample(final String markdown) {
			this.markdown = markdown;
		}

		@Override
		public List<String> serializeLines(final MarkdownSerializationOptions options) {
			return markdown.lines().toList();
		}
	}

	public static void main(final String[] args) throws IOException {

		final String markdown;
		try {
			final DocumentBuilder b = buildDocument();
			markdown = b.build().serialize(ALLOW_MARKDOWN);
		} catch (MarkdownSerializationException | ReflectiveOperationException e) {
			e.printStackTrace();
			return;
		}

		final File markdownFile = new File(README_FILE_NAME);
		try (final PrintWriter markdownWriter = new PrintWriter(markdownFile)) {
			markdownWriter.write(markdown);
		} catch (final FileNotFoundException e) {
			e.printStackTrace();
		}

	}

}
