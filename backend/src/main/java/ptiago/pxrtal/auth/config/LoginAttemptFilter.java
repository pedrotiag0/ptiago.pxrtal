package ptiago.pxrtal.auth.config;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/** Slows down password guessing: each address gets a few logins, then has to wait. */
// shortcut: counts in memory and per address, move it to the proxy once there are several backends
class LoginAttemptFilter extends OncePerRequestFilter {

	static final int MAX_ATTEMPTS = 5;

	static final Duration WINDOW = Duration.ofMinutes(15);

	private static final Logger log = LoggerFactory.getLogger(LoginAttemptFilter.class);

	private final Map<String, Attempts> attemptsByAddress = new ConcurrentHashMap<>();

	private final RequestMatcher login;

	private final InstantSource clock;

	LoginAttemptFilter(RequestMatcher login, InstantSource clock) {
		this.login = login;
		this.clock = clock;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !login.matches(request);
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		Instant now = clock.instant();
		String address = request.getRemoteAddr();
		attemptsByAddress.values().removeIf(attempts -> !now.isBefore(attempts.end()));

		// Counted before the password is checked, so parallel guesses cannot slip through
		Attempts attempts = attemptsByAddress.merge(address, new Attempts(1, now.plus(WINDOW)),
				(old, first) -> new Attempts(old.count() + 1, old.end()));

		if (attempts.count() > MAX_ATTEMPTS) {
			if (attempts.count() == MAX_ATTEMPTS + 1) {
				log.warn("Too many logins from {}, refusing more until {}", address, attempts.end());
			}
			response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(Duration.between(now, attempts.end()).toSeconds()));
			response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
			return;
		}

		chain.doFilter(request, response);

		if (response.getStatus() == HttpStatus.NO_CONTENT.value()) {
			attemptsByAddress.remove(address);
		}
	}

	private record Attempts(int count, Instant end) {
	}

}
