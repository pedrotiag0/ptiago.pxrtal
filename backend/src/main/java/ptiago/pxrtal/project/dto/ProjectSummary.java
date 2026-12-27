package ptiago.pxrtal.project.dto;

import java.util.List;

import ptiago.pxrtal.project.entity.Stage;

/** A project in the list. */
public record ProjectSummary(String slug, String title, String summary, Stage stage, boolean published,
		String imageUrl, List<String> tags) {
}
