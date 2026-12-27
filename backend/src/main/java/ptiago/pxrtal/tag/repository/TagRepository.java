package ptiago.pxrtal.tag.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import ptiago.pxrtal.tag.entity.Tag;

public interface TagRepository extends Repository<Tag, Long> {

	@Query("select distinct t.name from Project p join p.tags t where p.published order by t.name")
	List<String> findNamesOnPublishedProjects();

	Optional<Tag> findByName(String name);

	Tag save(Tag tag);

}
