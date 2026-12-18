package de.relimit.commons.markdown;

import java.util.Optional;

public class Fences {

	private static final Fences NONE = new Fences(null, null);

	private final String leading;

	private final String trailing;

	private Fences(final String leading, final String trailing) {
		this.leading = leading;
		this.trailing = trailing;
	}

	public Optional<String> getLeading() {
		return Optional.ofNullable(leading);
	}

	public Optional<String> getTrailing() {
		return Optional.ofNullable(trailing);
	}

	public String fence(final String string) {
		final int b = (leading != null ? 2 : 0) + (trailing != null ? 1 : 0);
		switch (b) {
		case 0:
			return string;
		case 1:
			return string + trailing;
		case 2:
			return leading + string;
		case 3:
			return leading + string + trailing;
		default:
			throw new AssertionError(b + " should not be found at this point.");
		}
	}

	/** A backtick delimiter longer than any run in the content. */
	public static String backticks(final String content, final int minimum) {
		int length = minimum;
		int run = 0;
		for (int index = 0; index < content.length(); index++) {
			run = content.charAt(index) == '`' ? run + 1 : 0;
			length = Math.max(length, run + 1);
		}
		return "`".repeat(length);
	}

	public static final Fences between(final String leftFence, final String rightFence) {
		return new Fences(leftFence, rightFence);
	}

	public static final Fences rightOf(final String leftFence) {
		return new Fences(leftFence, null);
	}

	public static final Fences leftOf(final String rightFence) {
		return new Fences(null, rightFence);
	}

	public static final Fences none() {
		return NONE;
	}

}
