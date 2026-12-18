package de.relimit.commons.markdown.blockelement.admonition;

import de.relimit.commons.markdown.blockelement.BlockElementNodeBuilder;
import de.relimit.commons.markdown.builder.MarkdownSerializableAppender;
import de.relimit.commons.markdown.span.SpanElementNodeBuilder;

/**
 * @param <P>
 *            The parent builder to continue building on the parent after
 *            {@link #end()}
 */
public class AdmonitionBuilder<P> extends BlockElementNodeBuilder<P, AdmonitionBuilder<P>, Admonition> {

	public AdmonitionBuilder() {
		this(Title.NO_TITLE);
	}

	public AdmonitionBuilder(final Title title, final MarkdownSerializableAppender<P, Admonition> parentAppender) {
		super(new Admonition(title), parentAppender);
	}

	public AdmonitionBuilder(final Title title) {
		super(new Admonition(title));
	}

	public AdmonitionBuilder<P> title(final Title title) {
		getElement().setTitle(title);
		return this;
	}

	public AdmonitionBuilder<P> defaultTitle() {
		return title(Title.DEFAULT_TITLE);
	}

	public AdmonitionBuilder<P> noTitle() {
		return title(Title.NO_TITLE);
	}

	public SpanElementNodeBuilder<AdmonitionBuilder<P>, Title> startTitle() {
		return new SpanElementNodeBuilder<>(new Title(), this::title);
	}

	public AdmonitionBuilder<P> type(final Type type) {
		getElement().setType(type);
		return this;
	}

	public AdmonitionBuilder<P> display(final Display display) {
		getElement().setDisplay(display);
		return this;
	}

	public AdmonitionBuilder<P> expansion(final Expansion expansion) {
		getElement().setExpansion(expansion);
		return this;
	}

	@Override
	protected AdmonitionBuilder<P> getBuilder() {
		return this;
	}

}
