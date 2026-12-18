package de.relimit.commons.markdown;

@SuppressWarnings("serial")
public class MarkdownSerializationException extends Exception {

	public MarkdownSerializationException() {
	}

	public MarkdownSerializationException(final String s) {
		super(s);
	}

	public MarkdownSerializationException(final String s, final Throwable throwable) {
		super(s, throwable);
	}

	public MarkdownSerializationException(final Throwable throwable) {
		super(throwable);
	}

}
