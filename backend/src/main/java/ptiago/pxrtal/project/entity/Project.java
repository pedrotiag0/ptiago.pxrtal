package ptiago.pxrtal.project.entity;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Version;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import ptiago.pxrtal.project.dto.ProjectForm;
import ptiago.pxrtal.tag.entity.Tag;

@Entity
public class Project {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	/** Refuses to save an edit made on an outdated copy. */
	@Version
	private Long version;

	private String slug;

	private String title;

	private String summary;

	private String description;

	@Enumerated(EnumType.STRING)
	private Stage stage;

	private boolean published;

	private String repoUrl;

	private String demoUrl;

	private String imageUrl;

	@CreationTimestamp
	private Instant createdAt;

	@UpdateTimestamp
	private Instant updatedAt;

	@ManyToMany
	@JoinTable(name = "project_tag", inverseJoinColumns = @JoinColumn(name = "tag_id"))
	@OrderBy("name")
	private Set<Tag> tags = new HashSet<>();

	protected Project() {
	}

	public Project(ProjectForm form, Set<Tag> tags) {
		update(form, tags);
	}

	public void update(ProjectForm form, Set<Tag> tags) {
		this.slug = form.slug();
		this.title = form.title();
		this.summary = form.summary();
		this.description = form.description();
		this.stage = form.stage();
		this.published = form.published();
		this.repoUrl = form.repoUrl();
		this.demoUrl = form.demoUrl();
		this.tags = tags;
	}

	public Long getVersion() {
		return version;
	}

	public String getSlug() {
		return slug;
	}

	public String getTitle() {
		return title;
	}

	public String getSummary() {
		return summary;
	}

	public String getDescription() {
		return description;
	}

	public Stage getStage() {
		return stage;
	}

	public boolean isPublished() {
		return published;
	}

	public String getRepoUrl() {
		return repoUrl;
	}

	public String getDemoUrl() {
		return demoUrl;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public Set<Tag> getTags() {
		return tags;
	}

}
