package ptiago.pxrtal.project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.Repository;

import ptiago.pxrtal.project.entity.Project;

public interface ProjectRepository extends Repository<Project, Long> {

	List<Project> findByPublishedTrueOrderByIdDesc();

	Optional<Project> findBySlugAndPublishedTrue(String slug);

}
