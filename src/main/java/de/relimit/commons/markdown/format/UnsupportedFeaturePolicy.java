package de.relimit.commons.markdown.format;

public enum UnsupportedFeaturePolicy {
	/** Reject the first unsupported feature. */
	STRICT,
	/** Preserve the content using a portable representation. */
	FALLBACK,
	/**
	 * Emit the original extension syntax even if the target cannot interpret
	 * it.
	 */
	PASSTHROUGH
}
