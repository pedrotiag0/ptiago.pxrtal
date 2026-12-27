package ptiago.pxrtal.auth.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import ptiago.pxrtal.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTests {

	@Autowired
	MockMvc mvc;

	@Test
	void logsInAndOut() throws Exception {
		var session = (MockHttpSession) mvc.perform(login("test-password").with(csrf()))
			.andExpect(status().isNoContent())
			.andReturn()
			.getRequest()
			.getSession();

		mvc.perform(get("/auth/me").session(session))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.username").value("test-admin"));

		mvc.perform(post("/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
		mvc.perform(get("/auth/me").session(session)).andExpect(status().isUnauthorized());
	}

	@Test
	void refusesAWrongPassword() throws Exception {
		mvc.perform(login("wrong").with(csrf())).andExpect(status().isUnauthorized());
	}

	@Test
	void refusesEvenTheRightPasswordAfterTooManyAttempts() throws Exception {
		for (int i = 0; i < 5; i++) {
			mvc.perform(login("wrong").with(csrf()).with(remoteAddress("203.0.113.1")))
				.andExpect(status().isUnauthorized());
		}
		mvc.perform(login("test-password").with(csrf()).with(remoteAddress("203.0.113.1")))
			.andExpect(status().isTooManyRequests())
			.andExpect(header().exists("Retry-After"));
	}

	@Test
	void refusesALoginSentFromAnotherSite() throws Exception {
		mvc.perform(login("test-password")).andExpect(status().isForbidden());
	}

	@Test
	void visitorsCanOnlyRead() throws Exception {
		mvc.perform(get("/projects")).andExpect(status().isOk());
		mvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
		mvc.perform(post("/projects").with(csrf())).andExpect(status().isUnauthorized());
		mvc.perform(get("/admin/projects")).andExpect(status().isUnauthorized());
	}

	private static RequestPostProcessor remoteAddress(String address) {
		return request -> {
			request.setRemoteAddr(address);
			return request;
		};
	}

	private static MockHttpServletRequestBuilder login(String password) {
		return post("/auth/login").param("username", "test-admin").param("password", password);
	}

}
