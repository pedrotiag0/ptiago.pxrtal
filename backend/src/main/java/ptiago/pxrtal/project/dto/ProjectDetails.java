package ptiago.pxrtal.project.dto;

import java.util.List;

import ptiago.pxrtal.project.entity.Stage;

/** What a visitor sees of a project once it is open. */
public record ProjectDetails(String slug, String title, String summary, String description, Stage stage,
		String repoUrl, String demoUrl, String imageUrl, List<String> tags) {
}
