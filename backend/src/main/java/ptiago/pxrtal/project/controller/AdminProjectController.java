package ptiago.pxrtal.project.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ptiago.pxrtal.project.dto.ProjectDetails;
import ptiago.pxrtal.project.dto.ProjectForm;
import ptiago.pxrtal.project.dto.ProjectSummary;
import ptiago.pxrtal.project.service.ProjectService;

/** Only for the logged-in owner: see SecurityConfig. */
@RestController
@RequestMapping("/admin/projects")
class AdminProjectController {

	private final ProjectService projects;

	AdminProjectController(ProjectService projects) {
		this.projects = projects;
	}

	@GetMapping
	List<ProjectSummary> list() {
		return projects.listAll();
	}

	@GetMapping("/{slug}/sticker")
	ResponseEntity<String> sticker(@PathVariable String slug) {
		return StickerResponse.of(projects.findSticker(slug));
	}

	@GetMapping("/{slug}")
	ProjectDetails details(@PathVariable String slug) {
		return projects.find(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	ProjectSummary create(@Valid @RequestBody ProjectForm form) {
		return projects.create(form);
	}

	@PutMapping("/{slug}")
	ProjectSummary update(@PathVariable String slug, @Valid @RequestBody ProjectForm form) {
		return projects.update(slug, form).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	@DeleteMapping("/{slug}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void delete(@PathVariable String slug) {
		if (!projects.delete(slug)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
	}

}
