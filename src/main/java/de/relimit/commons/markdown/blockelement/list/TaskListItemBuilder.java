package de.relimit.commons.markdown.blockelement.list;

import de.relimit.commons.markdown.blockelement.paragraph.Paragraph;
import de.relimit.commons.markdown.builder.MarkdownSerializableAppender;

/**
 * @param <P>
 *            The parent builder to continue building on the parent after
 *            {@link #end()}
 */
public class TaskListItemBuilder<P> extends ListItemBuilder<P, TaskListItemBuilder<P>, TaskListItem> {

	public TaskListItemBuilder(final TaskListItem listItem,
			final MarkdownSerializableAppender<P, TaskListItem> parentAppender) {
		super(listItem, parentAppender);
	}

	public TaskListItemBuilder(final Paragraph title) {
		super(new TaskListItem(title, false));
	}

	public TaskListItemBuilder<P> incomplete() {
		return completed(false);
	}

	public TaskListItemBuilder<P> complete() {
		return completed(true);
	}

	public TaskListItemBuilder<P> completed(final boolean completed) {
		getElement().setCompleted(completed);
		return this;
	}

	@Override
	protected TaskListItemBuilder<P> getBuilder() {
		return this;
	}

}
