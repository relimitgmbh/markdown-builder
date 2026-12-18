package de.relimit.commons.markdown.span;

import java.util.function.Function;

import de.relimit.commons.markdown.builder.MarkdownSerializableAppender;
import de.relimit.commons.markdown.builder.NodeBuilder;
import de.relimit.commons.markdown.span.emphasis.Emphasis;
import de.relimit.commons.markdown.span.emphasis.Emphasis.Type;
import de.relimit.commons.markdown.span.textual.Code;
import de.relimit.commons.markdown.span.textual.PlainText;

/**
 *
 * @param <P>
 *            The parent builder to continue building on the parent after
 *            {@link #end()}
 * @param <BE>
 *            The element that is built by this builder
 */
public class SpanElementNodeBuilder<P, BE extends SpanElementNode>
		extends NodeBuilder<P, SpanElementNodeBuilder<P, BE>, BE, SpanElement> {

	public SpanElementNodeBuilder(final BE element, final MarkdownSerializableAppender<P, BE> parent) {
		super(element, parent);
	}

	public SpanElementNodeBuilder(final BE element) {
		super(element);
	}

	@Override
	protected SpanElementNodeBuilder<P, BE> getBuilder() {
		return this;
	}

	// Emphasis

	public SpanElementNodeBuilder<SpanElementNodeBuilder<P, BE>, Emphasis> startEmphasis(final Type type) {
		return new SpanElementNodeBuilder<>(new Emphasis(type), this::append);
	}

	public SpanElementNodeBuilder<P, BE> emphasis(final Type type, final Object stringifyable) {
		return startEmphasis(type).plainText(stringifyable).end();
	}

	// Hyperlink

	public SpanElementNodeBuilder<P, BE> hyperlink(final String url) {
		return append(new HyperLink(url));
	}

	public SpanElementNodeBuilder<P, BE> hyperlink(final String url, final Object stringifyable) {
		return append(new HyperLink(url, stringifyable));
	}

	// Code

	public SpanElementNodeBuilder<P, BE> code(final Object stringifyable) {
		return append(new Code(stringifyable));
	}

	public SpanElementNodeBuilder<P, BE> code(final Class<?> clazz, final Function<Class<?>, String> clazzNamer) {
		return code(clazzNamer.apply(clazz));
	}

	public SpanElementNodeBuilder<P, BE> code(final Class<?> clazz) {
		return code(clazz, Class::getSimpleName);
	}

	// Plain text

	public SpanElementNodeBuilder<P, BE> plainText(final Object stringifyable) {
		return append(new PlainText(stringifyable));
	}

	public SpanElementNodeBuilder<P, BE> newLine() {
		return append(new PlainText(System.lineSeparator()));
	}

}
