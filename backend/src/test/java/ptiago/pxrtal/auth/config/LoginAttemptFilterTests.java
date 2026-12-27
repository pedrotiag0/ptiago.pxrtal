package ptiago.pxrtal.auth.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class LoginAttemptFilterTests {

	Instant now = Instant.parse("2026-12-26T12:00:00Z");

	LoginAttemptFilter filter = new LoginAttemptFilter(request -> true, () -> now);

	@Test
	void refusesFurtherLoginsUntilTheWindowEnds() throws Exception {
		for (int i = 0; i < LoginAttemptFilter.MAX_ATTEMPTS; i++) {
			assertThat(login("203.0.113.1", 401)).isEqualTo(401);
		}
		assertThat(login("203.0.113.1", 204)).isEqualTo(429);
		assertThat(login("203.0.113.2", 401)).as("another address").isEqualTo(401);

		now = now.plus(LoginAttemptFilter.WINDOW);
		assertThat(login("203.0.113.1", 204)).isEqualTo(204);
	}

	@Test
	void startsOverAfterASuccessfulLogin() throws Exception {
		for (int i = 0; i < LoginAttemptFilter.MAX_ATTEMPTS * 2; i++) {
			assertThat(login("203.0.113.1", i % 2 == 0 ? 401 : 204)).isNotEqualTo(429);
		}
	}

	private int login(String address, int answer) throws Exception {
		var request = new MockHttpServletRequest("POST", "/auth/login");
		request.setRemoteAddr(address);
		var response = new MockHttpServletResponse();
		filter.doFilter(request, response, (req, res) -> response.setStatus(answer));
		return response.getStatus();
	}

}
