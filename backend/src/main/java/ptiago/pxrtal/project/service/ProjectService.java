package ptiago.pxrtal.project.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ptiago.pxrtal.project.dto.ProjectDetails;
import ptiago.pxrtal.project.dto.ProjectSummary;
import ptiago.pxrtal.project.entity.Project;
import ptiago.pxrtal.project.repository.ProjectRepository;

@Service
public class ProjectService {

	private final ProjectRepository projects;

	ProjectService(ProjectRepository projects) {
		this.projects = projects;
	}

	public List<ProjectSummary> listPublished() {
		return projects.findByPublishedTrueOrderByIdDesc().stream().map(this::toSummary).toList();
	}

	public Optional<ProjectDetails> findPublished(String slug) {
		return projects.findBySlugAndPublishedTrue(slug).map(this::toDetails);
	}

	private ProjectSummary toSummary(Project project) {
		return new ProjectSummary(project.getSlug(), project.getTitle(), project.getSummary(), project.getStage(),
				project.getImageUrl());
	}

	private ProjectDetails toDetails(Project project) {
		return new ProjectDetails(project.getSlug(), project.getTitle(), project.getSummary(),
				project.getDescription(), project.getStage(), project.getRepoUrl(), project.getDemoUrl(),
				project.getImageUrl());
	}

}
