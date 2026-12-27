package ptiago.pxrtal.tag.service;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ptiago.pxrtal.tag.entity.Tag;
import ptiago.pxrtal.tag.repository.TagRepository;

@Service
@Transactional(readOnly = true)
public class TagService {

	private final TagRepository tags;

	TagService(TagRepository tags) {
		this.tags = tags;
	}

	/** Leaves out tags that only drafts use: they would filter to nothing, and reveal the draft. */
	public List<String> listPublished() {
		return tags.findNamesOnPublishedProjects();
	}

	/** The tags with these names, in alphabetical order. "Java" and " java" are the same tag. */
	@Transactional
	public Set<Tag> findOrCreate(Collection<String> names) {
		return names.stream()
			.map(name -> name.strip().toLowerCase(Locale.ROOT))
			.distinct()
			.sorted()
			.map(name -> tags.findByName(name).orElseGet(() -> tags.save(new Tag(name))))
			.collect(Collectors.toCollection(LinkedHashSet::new));
	}

}
