package ptiago.pxrtal.tag.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ptiago.pxrtal.tag.service.TagService;

@RestController
@RequestMapping("/tags")
class TagController {

	private final TagService tags;

	TagController(TagService tags) {
		this.tags = tags;
	}

	@GetMapping
	List<String> list() {
		return tags.listPublished();
	}

}
