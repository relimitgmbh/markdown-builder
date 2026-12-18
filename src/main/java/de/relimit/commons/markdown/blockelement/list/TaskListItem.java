package de.relimit.commons.markdown.blockelement.list;

import de.relimit.commons.markdown.blockelement.paragraph.Paragraph;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;

public class TaskListItem extends ListItem {

	private boolean completed;

	public TaskListItem(final Paragraph title, final boolean completed) {
		super(title);
		this.completed = completed;
	}

	public boolean isCompleted() {
		return completed;
	}

	public void setCompleted(final boolean completed) {
		this.completed = completed;
	}

	@Override
	protected String getMarker(final MarkdownSerializationOptions options) {
		return "- [" + (completed ? "x" : " ") + "]";
	}

}
