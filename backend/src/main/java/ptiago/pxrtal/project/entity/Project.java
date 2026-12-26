package ptiago.pxrtal.project.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Project {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id; // shouldnt be long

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

	public String getRepoUrl() {
		return repoUrl;
	}

	public String getDemoUrl() {
		return demoUrl;
	}

	public String getImageUrl() {
		return imageUrl;
	}

}
