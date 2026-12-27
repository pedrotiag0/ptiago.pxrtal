package ptiago.pxrtal.project.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import ptiago.pxrtal.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminProjectControllerTests {

	static final String PROJECT = """
			{"title": "New", "slug": "new", "summary": "Just added", "description": "", "stage": "IDEA", "published": true,
			 "repoUrl": "https://example.com/new", "demoUrl": null, "tags": [" Rust", "java", "rust"]}
			""";

	@Autowired
	MockMvc mvc;

	@Autowired
	EntityManager entities;

	@Test
	void createsAProjectThatVisitorsSee() throws Exception {
		mvc.perform(create(PROJECT).with(user("me")))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.slug").value("new"))
			.andExpect(jsonPath("$.tags", contains("java", "rust")));
		entities.flush();
		entities.clear();

		mvc.perform(get("/projects")).andExpect(jsonPath("$[0].slug").value("new"));
		mvc.perform(get("/projects/new")).andExpect(jsonPath("$.repoUrl").value("https://example.com/new"));
		mvc.perform(get("/tags")).andExpect(jsonPath("$", hasItem("rust")));
	}

	@Test
	void createsAProjectWithoutTags() throws Exception {
		mvc.perform(create(PROJECT.replace("\" Rust\", \"java\", \"rust\"", "")).with(user("me")))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.tags").isEmpty());
	}

	@Test
	void refusesASlugThatIsTaken() throws Exception {
		mvc.perform(create(PROJECT.replace("\"new\"", "\"ptiago-pxrtal\"")).with(user("me")))
			.andExpect(status().isConflict());
	}

	@ParameterizedTest
	@CsvSource({ "\"New\", \" \"", "\"new\", \"Not a slug\"", "\"IDEA\", \"UNKNOWN\"",
			"https://example.com/new, javascript:alert(1)", "\" Rust\", \"\"" })
	void refusesInvalidInput(String valid, String invalid) throws Exception {
		assertThat(PROJECT).contains(valid);
		mvc.perform(create(PROJECT.replace(valid, invalid)).with(user("me"))).andExpect(status().isBadRequest());
	}

	@Test
	void keepsDraftsFromVisitorsUntilPublished() throws Exception {
		String draft = PROJECT.replace("\"published\": true", "\"published\": false");
		mvc.perform(create(draft).with(user("me"))).andExpect(status().isCreated());
		entities.flush();
		entities.clear();

		mvc.perform(get("/projects")).andExpect(jsonPath("$[*].slug", not(hasItem("new"))));
		mvc.perform(get("/projects/new")).andExpect(status().isNotFound());
		mvc.perform(get("/tags")).andExpect(jsonPath("$", not(hasItem("rust"))));
		mvc.perform(get("/admin/projects")).andExpect(status().isUnauthorized());
		mvc.perform(get("/admin/projects/new")).andExpect(status().isUnauthorized());

		mvc.perform(get("/admin/projects").with(user("me")))
			.andExpect(jsonPath("$[0].slug").value("new"))
			.andExpect(jsonPath("$[0].published").value(false));

		mvc.perform(edit("new", 0, PROJECT)).andExpect(status().isOk());
		entities.flush();
		mvc.perform(get("/projects")).andExpect(jsonPath("$[*].slug", hasItem("new")));
	}

	@Test
	void savesAnEditButNotOneMadeOnAnOutdatedCopy() throws Exception {
		mvc.perform(edit("ptiago-pxthon", 0, PROJECT)).andExpect(status().isOk());
		entities.flush();
		entities.clear();

		mvc.perform(get("/projects/ptiago-pxthon")).andExpect(status().isNotFound());
		mvc.perform(get("/projects/new"))
			.andExpect(jsonPath("$.title").value("New"))
			.andExpect(jsonPath("$.tags", contains("java", "rust")))
			.andExpect(jsonPath("$.version").value(1));

		mvc.perform(edit("new", 0, PROJECT.replace("Just added", "Outdated"))).andExpect(status().isPreconditionFailed());
		mvc.perform(get("/projects/new")).andExpect(jsonPath("$.summary").value("Just added"));
	}

	@Test
	void refusesAnEditOfAnUnknownProjectOrToATakenSlug() throws Exception {
		mvc.perform(edit("missing", 0, PROJECT)).andExpect(status().isNotFound());
		mvc.perform(edit("ptiago-pxthon", 0, PROJECT.replace("\"new\"", "\"ptiago-pxrtal\"")))
			.andExpect(status().isConflict());
	}

	@Test
	void servesTheStickerAndKeepsItWhenAnEditHasNone() throws Exception {
		mvc.perform(create(withSticker("<svg xmlns='http://www.w3.org/2000/svg'><title>é</title></svg>")).with(user("me")))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.stickerHash").isNotEmpty());
		mvc.perform(edit("new", 0, PROJECT)).andExpect(jsonPath("$.stickerHash").isNotEmpty());

		mvc.perform(get("/projects/new/sticker"))
			.andExpect(status().isOk())
			.andExpect(content().contentType("image/svg+xml;charset=UTF-8"))
			.andExpect(content().string(containsString("é")))
			.andExpect(header().string("Content-Security-Policy", containsString("sandbox")));
	}

	@Test
	void keepsTheStickerOfADraftFromVisitors() throws Exception {
		String draft = withSticker("<svg xmlns='http://www.w3.org/2000/svg'/>").replace("\"published\": true",
				"\"published\": false");
		mvc.perform(create(draft).with(user("me"))).andExpect(status().isCreated());

		mvc.perform(get("/projects/new/sticker")).andExpect(status().isNotFound());
		mvc.perform(get("/admin/projects/new/sticker")).andExpect(status().isUnauthorized());
		mvc.perform(get("/admin/projects/new/sticker").with(user("me"))).andExpect(status().isOk());
	}

	@ParameterizedTest
	@ValueSource(strings = { "not xml", "<html/>", "<svg/>",
			"<svg xmlns='http://www.w3.org/2000/svg'><script>alert(1)</script></svg>",
			"<svg xmlns='http://www.w3.org/2000/svg' onload='alert(1)'/>",
			"<!DOCTYPE svg [<!ENTITY x SYSTEM 'file:///etc/hostname'>]><svg xmlns='http://www.w3.org/2000/svg'>&x;</svg>" })
	void refusesAStickerThatIsNotAPlainSvg(String sticker) throws Exception {
		mvc.perform(create(withSticker(sticker)).with(user("me"))).andExpect(status().isBadRequest());
	}

	@Test
	void deletesOnlyTheGivenProject() throws Exception {
		mvc.perform(delete("/admin/projects/ptiago-pxthon").with(csrf()).with(user("me")))
			.andExpect(status().isNoContent());
		entities.flush();
		entities.clear();

		mvc.perform(get("/projects")).andExpect(jsonPath("$[*].slug", contains("ptiago-pxrtal")));
		mvc.perform(delete("/admin/projects/ptiago-pxthon").with(csrf()).with(user("me")))
			.andExpect(status().isNotFound());
	}

	@Test
	void refusesVisitors() throws Exception {
		mvc.perform(create(PROJECT)).andExpect(status().isUnauthorized());
		mvc.perform(get("/projects/new")).andExpect(status().isNotFound());

		mvc.perform(delete("/admin/projects/ptiago-pxthon").with(csrf())).andExpect(status().isUnauthorized());
		mvc.perform(put("/admin/projects/ptiago-pxthon").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(PROJECT))
			.andExpect(status().isUnauthorized());
		mvc.perform(get("/projects/ptiago-pxthon")).andExpect(jsonPath("$.title").value("ptiago.pxthon"));
	}

	private static String withSticker(String svg) {
		return PROJECT.replaceFirst("\\{", "{\"sticker\": \"" + svg + "\", ");
	}

	private static MockHttpServletRequestBuilder edit(String slug, int version, String project) {
		return put("/admin/projects/" + slug).with(csrf())
			.with(user("me"))
			.contentType(MediaType.APPLICATION_JSON)
			.content(project.replaceFirst("\\{", "{\"version\": " + version + ", "));
	}

	private static MockHttpServletRequestBuilder create(String project) {
		return post("/admin/projects").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(project);
	}

}
