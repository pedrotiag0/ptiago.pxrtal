package ptiago.pxrtal.project.dto;

import java.util.List;

import ptiago.pxrtal.project.entity.Stage;

/** A project once it is open. The version goes back with an edit, see ProjectForm. */
public record ProjectDetails(String slug, String title, String summary, String description, Stage stage,
		boolean published, String repoUrl, String demoUrl, String stickerHash, String color, List<String> tags,
		Long version) {
}
