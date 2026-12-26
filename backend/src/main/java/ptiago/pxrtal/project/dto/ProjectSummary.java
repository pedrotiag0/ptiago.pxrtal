package ptiago.pxrtal.project.dto;

import java.util.List;

import ptiago.pxrtal.project.entity.Stage;

/** What a visitor sees of a project in the list. */
public record ProjectSummary(String slug, String title, String summary, Stage stage, String imageUrl,
		List<String> tags) {
}
