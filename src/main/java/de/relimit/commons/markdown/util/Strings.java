package de.relimit.commons.markdown.util;

import java.util.Arrays;
import java.util.List;

import de.relimit.commons.markdown.MarkdownSerializable;
import de.relimit.commons.markdown.blockelement.table.Alignment;
import de.relimit.commons.markdown.configuration.MarkdownSerializationOptions;

public class Strings {

	private Strings() {
		// utility class
	}

	public static String fillUpAligned(final String value, final String fill, final int length,
			final Alignment alignment) {
		switch (alignment) {
		case RIGHT:
			return fillUpRightAligned(value, fill, length);
		case CENTER:
			return fillUpCenterAligned(value, fill, length);
		case LEFT:
		case NEUTRAL:
			return fillUpLeftAligned(value, fill, length);
		default:
			throw Alignment.illegalAlignment(alignment);
		}
	}

	public static String fillUpLeftAligned(final String value, final String fill, final int length) {
		if (value.length() >= length) {
			return value;
		}
		final StringBuilder valueBuilder = new StringBuilder(length);
		valueBuilder.append(value);
		while (valueBuilder.length() < length) {
			valueBuilder.append(fill);
		}
		return valueBuilder.toString();
	}

	public static String fillUpRightAligned(final String value, final String fill, final int length) {
		final int valueLength = value.length();
		if (valueLength >= length) {
			return value;
		}
		final StringBuilder valueBuilder = new StringBuilder(length);
		final int fillLength = length - valueLength;
		while (valueBuilder.length() < fillLength) {
			valueBuilder.append(fill);
		}
		valueBuilder.append(value);
		return valueBuilder.toString();
	}

	public static String fillUpCenterAligned(final String value, final String fill, final int length) {
		final int valueLength = value.length();
		if (valueLength >= length) {
			return value;
		}
		final int fillLeftCount = (length - valueLength) / 2 / fill.length();
		final StringBuilder valueBuilder = new StringBuilder(length);
		for (int i = 0; i < fillLeftCount; i++) {
			valueBuilder.append(fill);
		}
		valueBuilder.append(value);
		while (valueBuilder.length() < length) {
			valueBuilder.append(fill);
		}
		return valueBuilder.toString();
	}

	/**
	 * Handles UNIX and Windows
	 *
	 * @param string
	 * @return
	 */
	public static List<String> splitLines(final String string) {
		/*
		 * Since Java 8 "\R" matches line breaks including unicode characters.
		 * The -1 disables the limit which leads to trailing and leading line
		 * breaks to be recognized as separate lines.
		 */
		return Arrays.asList(string.split("\\R", -1));
	}

	public static String fill(final int length, final char filler) {
		return fill(length, String.valueOf(filler));
	}

	public static String fill(final int length, final String filler) {
		if (length <= 0) {
			return "";
		}
		final StringBuffer buffer = new StringBuffer();
		for (int i = 0; i < length; i++) {
			buffer.append(filler);
		}
		return buffer.toString();
	}

	public static String spaces(final int length) {
		return fill(length, " ");
	}

	/**
	 * Mainly a utility method for a safe toString implementation.
	 *
	 * @param markdownSerializable
	 * @return
	 */
	public static String stringify(final MarkdownSerializable markdownSerializable) {
		return markdownSerializable.getSerialized(MarkdownSerializationOptions.DEFAULT_OPTIONS,
				markdownSerializable.getClass().getSimpleName());
	}

}