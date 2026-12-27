package ptiago.pxrtal.project.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import ptiago.pxrtal.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProjectControllerTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void listsPublishedProjectsButNotDrafts() throws Exception {
		jdbc.update("INSERT INTO project (slug, title, summary, stage) VALUES ('draft', 'Draft', 'Hidden', 'IDEA')");

		mvc.perform(get("/projects"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].slug", hasItem("ptiago-pxrtal")))
			.andExpect(jsonPath("$[*].slug", not(hasItem("draft"))));
	}

	@Test
	void listsNewestProjectsFirst() throws Exception {
		mvc.perform(get("/projects"))
			.andExpect(jsonPath("$[*].slug", contains("ptiago-pxthon", "ptiago-pxrtal")));
	}

	@Test
	void ordersProjectsCreatedAtTheSameTimeById() throws Exception {
		jdbc.update("""
				INSERT INTO project (id, slug, title, summary, stage, published, created_at) VALUES
				('00000000-0000-0000-0000-000000000002', 'second', 'B', 'b', 'IDEA', true, '2020-01-01Z'),
				('00000000-0000-0000-0000-000000000003', 'third', 'C', 'c', 'IDEA', true, '2020-01-01Z'),
				('00000000-0000-0000-0000-000000000001', 'first', 'A', 'a', 'IDEA', true, '2020-01-01Z')
				""");

		mvc.perform(get("/projects"))
			.andExpect(jsonPath("$[*].slug", contains("ptiago-pxthon", "ptiago-pxrtal", "third", "second", "first")));
	}

	@Test
	void filtersByTagAndStillShowsAllTagsOfAProject() throws Exception {
		mvc.perform(get("/projects").param("tag", "java"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].slug", hasItem("ptiago-pxrtal")))
			.andExpect(jsonPath("$[*].slug", not(hasItem("ptiago-pxthon"))))
			.andExpect(jsonPath("$[*].tags", everyItem(hasItem("java"))))
			.andExpect(jsonPath("$[?(@.slug == 'ptiago-pxrtal')].tags[*]", contains("java", "react", "spring")));

		mvc.perform(get("/projects").param("tag", "unknown")).andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void severalTagsMustAllMatch() throws Exception {
		mvc.perform(get("/projects").param("tag", "java", "react"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].slug", hasItem("ptiago-pxrtal")));

		mvc.perform(get("/projects").param("tag", "java", "python"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].slug", not(hasItem("ptiago-pxrtal"))))
			.andExpect(jsonPath("$[*].slug", not(hasItem("ptiago-pxthon"))));
	}

	@Test
	void showsAPublishedProject() throws Exception {
		mvc.perform(get("/projects/ptiago-pxrtal"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.title").value("ptiago.pxrtal"))
			.andExpect(jsonPath("$.repoUrl").value("https://github.com/pedrotiag0/ptiago.pxrtal"));
	}

	@Test
	void hidesDraftsAndUnknownProjects() throws Exception {
		jdbc.update("INSERT INTO project (slug, title, summary, stage) VALUES ('draft', 'Draft', 'Hidden', 'IDEA')");

		mvc.perform(get("/projects/draft")).andExpect(status().isNotFound());
		mvc.perform(get("/projects/missing"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
	}

}
