package ptiago.pxrtal.tag.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ptiago.pxrtal.tag.repository.TagRepository;

@Service
public class TagService {

	private final TagRepository tags;

	TagService(TagRepository tags) {
		this.tags = tags;
	}

	/** Leaves out tags that only drafts use: they would filter to nothing, and reveal the draft. */
	public List<String> listPublished() {
		return tags.findNamesOnPublishedProjects();
	}

}
