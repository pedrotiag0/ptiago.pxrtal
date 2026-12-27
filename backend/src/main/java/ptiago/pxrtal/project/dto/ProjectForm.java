package ptiago.pxrtal.project.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.hibernate.validator.constraints.URL;

import ptiago.pxrtal.project.entity.Stage;
import ptiago.pxrtal.project.validation.SafeSvg;

/**
 * What the form sends to add or edit a project. The links become clickable, so only web addresses are allowed.
 *
 * @param sticker the SVG itself, or null to keep the current one
 * @param version the one that was edited, or null for a new project
 */
public record ProjectForm(
		@NotBlank @Size(max = 100) String title,
		@NotNull @Size(max = 100) @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") String slug,
		@NotBlank @Size(max = 200) String summary,
		@NotNull @Size(max = 10_000) String description,
		@NotNull Stage stage,
		@NotNull Boolean published,
		@Size(max = 500) @URL(regexp = "https?://.+") String repoUrl,
		@Size(max = 500) @URL(regexp = "https?://.+") String demoUrl,
		@NotNull @Size(max = 10) List<@NotBlank @Size(max = 30) String> tags,
		@Size(max = 200_000) @SafeSvg String sticker,
		@Pattern(regexp = "#[0-9a-f]{6}") String color,
		Long version) {
}
