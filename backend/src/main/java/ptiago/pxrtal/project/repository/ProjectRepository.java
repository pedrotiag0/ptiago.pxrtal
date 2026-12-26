package ptiago.pxrtal.project.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.repository.Repository;

import ptiago.pxrtal.project.entity.Project;

public interface ProjectRepository extends Repository<Project, UUID> {

	List<Project> findByPublishedTrueOrderByCreatedAtDesc();

	Optional<Project> findBySlugAndPublishedTrue(String slug);

}
