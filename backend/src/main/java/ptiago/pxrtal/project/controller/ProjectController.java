package ptiago.pxrtal.project.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ptiago.pxrtal.project.dto.ProjectDetails;
import ptiago.pxrtal.project.dto.ProjectSummary;
import ptiago.pxrtal.project.service.ProjectService;

@RestController
@RequestMapping("/projects")
class ProjectController {

	private final ProjectService projects;

	ProjectController(ProjectService projects) {
		this.projects = projects;
	}

	@GetMapping
	List<ProjectSummary> list(@RequestParam(defaultValue = "") List<String> tag) {
		return projects.listPublished(tag);
	}

	@GetMapping("/{slug}/sticker")
	ResponseEntity<String> sticker(@PathVariable String slug) {
		return StickerResponse.of(projects.findPublishedSticker(slug));
	}

	@GetMapping("/{slug}")
	ProjectDetails details(@PathVariable String slug) {
		return projects.findPublished(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

}
