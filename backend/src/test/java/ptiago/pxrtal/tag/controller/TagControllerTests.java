package ptiago.pxrtal.tag.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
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
class TagControllerTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void listsTagsOfPublishedProjectsOnly() throws Exception {
		jdbc.update("INSERT INTO project (slug, title, summary, stage) VALUES ('draft', 'Draft', 'Hidden', 'IDEA')");
		jdbc.update("INSERT INTO tag (name) VALUES ('secret')");
		jdbc.update("INSERT INTO project_tag (project_id, tag_id) SELECT p.id, t.id FROM project p, tag t WHERE p.slug = 'draft' AND t.name = 'secret'");

		mvc.perform(get("/tags"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasItems("java", "python")))
			.andExpect(jsonPath("$", not(hasItem("secret"))));
	}

}
