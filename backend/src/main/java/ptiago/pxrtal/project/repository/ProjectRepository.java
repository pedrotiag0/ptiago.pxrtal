package ptiago.pxrtal.project.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.repository.Repository;

import ptiago.pxrtal.project.entity.Project;

public interface ProjectRepository extends Repository<Project, UUID> {

	List<Project> findByPublishedTrueOrderByCreatedAtDescIdDesc();

	Optional<Project> findBySlugAndPublishedTrue(String slug);

	List<Project> findAllByOrderByCreatedAtDescIdDesc();

	Optional<Project> findBySlug(String slug);

	boolean existsBySlug(String slug);

	Project save(Project project);

	/** How many were deleted: one, or none if the slug is unknown. */
	long deleteBySlug(String slug);

}
