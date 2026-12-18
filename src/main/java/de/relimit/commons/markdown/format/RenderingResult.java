package de.relimit.commons.markdown.format;

import java.util.List;

public record RenderingResult(String markdown, List<RenderingWarning> warnings) {
	public RenderingResult {
		warnings = List.copyOf(warnings);
	}
}
