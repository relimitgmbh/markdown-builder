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
