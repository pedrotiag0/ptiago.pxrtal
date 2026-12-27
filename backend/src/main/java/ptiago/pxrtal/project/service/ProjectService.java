package ptiago.pxrtal.project.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import ptiago.pxrtal.project.dto.ProjectDetails;
import ptiago.pxrtal.project.dto.ProjectForm;
import ptiago.pxrtal.project.dto.ProjectSummary;
import ptiago.pxrtal.project.entity.Project;
import ptiago.pxrtal.project.exception.SlugTakenException;
import ptiago.pxrtal.project.repository.ProjectRepository;
import ptiago.pxrtal.tag.entity.Tag;
import ptiago.pxrtal.tag.service.TagService;

@Service
@Transactional(readOnly = true)
public class ProjectService {

	private final ProjectRepository projects;

	private final TagService tags;

	ProjectService(ProjectRepository projects, TagService tags) {
		this.projects = projects;
		this.tags = tags;
	}

	/** The published projects that have all of the given tags, so every one of them when no tag is given. */
	public List<ProjectSummary> listPublished(List<String> tags) {
		// shortcut: filters in memory, move it to the query once there are thousands of projects
		return projects.findByPublishedTrueOrderByCreatedAtDescIdDesc()
			.stream()
			.map(this::toSummary)
			.filter(project -> project.tags().containsAll(tags))
			.toList();
	}

	public Optional<ProjectDetails> findPublished(String slug) {
		return projects.findBySlugAndPublishedTrue(slug).map(this::toDetails);
	}

	/** Drafts included, so only for the owner. */
	public List<ProjectSummary> listAll() {
		return projects.findAllByOrderByCreatedAtDescIdDesc().stream().map(this::toSummary).toList();
	}

	/** Drafts included, so only for the owner. */
	public Optional<ProjectDetails> find(String slug) {
		return projects.findBySlug(slug).map(this::toDetails);
	}

	public Optional<String> findPublishedSticker(String slug) {
		return projects.findBySlugAndPublishedTrue(slug).map(Project::getSticker);
	}

	/** Drafts included, so only for the owner. */
	public Optional<String> findSticker(String slug) {
		return projects.findBySlug(slug).map(Project::getSticker);
	}

	@Transactional
	public ProjectSummary create(ProjectForm form) {
		requireFree(form.slug());
		return toSummary(projects.save(new Project(form, tags.findOrCreate(form.tags()))));
	}

	@Transactional
	public Optional<ProjectSummary> update(String slug, ProjectForm form) {
		return projects.findBySlug(slug).map(project -> {
			// @Version alone only catches edits saved at the same moment, not a form left open for an hour
			if (!project.getVersion().equals(form.version())) {
				throw new ObjectOptimisticLockingFailureException(Project.class, slug);
			}
			if (!slug.equals(form.slug())) {
				requireFree(form.slug());
			}
			project.update(form, tags.findOrCreate(form.tags()));
			return toSummary(project);
		});
	}

	/** Whether there was such a project. */
	@Transactional
	public boolean delete(String slug) {
		return projects.deleteBySlug(slug) > 0;
	}

	private void requireFree(String slug) {
		if (projects.existsBySlug(slug)) {
			throw new SlugTakenException();
		}
	}

	private ProjectSummary toSummary(Project project) {
		return new ProjectSummary(project.getSlug(), project.getTitle(), project.getSummary(), project.getStage(),
				project.isPublished(), stickerHash(project), project.getColor(), tagNames(project));
	}

	private ProjectDetails toDetails(Project project) {
		return new ProjectDetails(project.getSlug(), project.getTitle(), project.getSummary(),
				project.getDescription(), project.getStage(), project.isPublished(), project.getRepoUrl(),
				project.getDemoUrl(), stickerHash(project), project.getColor(), tagNames(project), project.getVersion());
	}

	private String stickerHash(Project project) {
		String sticker = project.getSticker();
		return sticker == null ? null : DigestUtils.md5DigestAsHex(sticker.getBytes(StandardCharsets.UTF_8));
	}

	private List<String> tagNames(Project project) {
		return project.getTags().stream().map(Tag::getName).toList();
	}

}
