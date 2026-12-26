package ptiago.pxrtal.project.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ptiago.pxrtal.project.dto.ProjectDetails;
import ptiago.pxrtal.project.dto.ProjectSummary;
import ptiago.pxrtal.project.entity.Project;
import ptiago.pxrtal.project.repository.ProjectRepository;
import ptiago.pxrtal.tag.entity.Tag;

@Service
@Transactional(readOnly = true)
public class ProjectService {

	private final ProjectRepository projects;

	ProjectService(ProjectRepository projects) {
		this.projects = projects;
	}

	/** The published projects that have all of the given tags, so every one of them when no tag is given. */
	public List<ProjectSummary> listPublished(List<String> tags) {
		// shortcut: filters in memory, move it to the query once there are thousands of projects
		return projects.findByPublishedTrueOrderByCreatedAtDesc()
			.stream()
			.map(this::toSummary)
			.filter(project -> project.tags().containsAll(tags))
			.toList();
	}

	public Optional<ProjectDetails> findPublished(String slug) {
		return projects.findBySlugAndPublishedTrue(slug).map(this::toDetails);
	}

	private ProjectSummary toSummary(Project project) {
		return new ProjectSummary(project.getSlug(), project.getTitle(), project.getSummary(), project.getStage(),
				project.getImageUrl(), tagNames(project));
	}

	private ProjectDetails toDetails(Project project) {
		return new ProjectDetails(project.getSlug(), project.getTitle(), project.getSummary(),
				project.getDescription(), project.getStage(), project.getRepoUrl(), project.getDemoUrl(),
				project.getImageUrl(), tagNames(project));
	}

	private List<String> tagNames(Project project) {
		return project.getTags().stream().map(Tag::getName).toList();
	}

}
