package ptiago.pxrtal.project.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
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
		mvc.perform(get("/projects/missing")).andExpect(status().isNotFound());
	}

}
