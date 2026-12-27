package ptiago.pxrtal.project.dto;

import java.util.List;

import ptiago.pxrtal.project.entity.Stage;

/** A project in the list. The hash changes with the sticker, and is null without one. */
public record ProjectSummary(String slug, String title, String summary, Stage stage, boolean published,
		String stickerHash, String color, List<String> tags) {
}
