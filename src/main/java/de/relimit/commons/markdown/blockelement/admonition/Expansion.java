package de.relimit.commons.markdown.blockelement.admonition;

public enum Expansion {

	FIXED("!!!"),
	EXPANDABLE("???"),
	EXPANDED("???+");

	private final String marker;

	private Expansion(final String marker) {
		this.marker = marker;
	}

	public String getMarker() {
		return marker;
	}

}
