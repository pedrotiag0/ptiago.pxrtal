package ptiago.pxrtal.auth.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationEntryPointFailureHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

/** Visitors can read what is published. Everything else needs a login, new endpoints included. */
@Configuration
class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		// Spring redirects to a login page by default, but here React shows it
		var unauthorized = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);

		return http
			.authorizeHttpRequests(requests -> requests
				.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
				.requestMatchers(HttpMethod.GET, "/projects/**", "/tags").permitAll()
				.anyRequest().authenticated())
			.formLogin(login -> login
				.loginProcessingUrl("/auth/login")
				.successHandler((request, response, user) -> response.setStatus(HttpStatus.NO_CONTENT.value()))
				.failureHandler(new AuthenticationEntryPointFailureHandler(unauthorized)))
			.logout(logout -> logout
				.logoutUrl("/auth/logout")
				.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
			.exceptionHandling(errors -> errors.authenticationEntryPoint(unauthorized))
			// It would start a session for every visitor who is refused
			.requestCache(cache -> cache.disable())
			.csrf(csrf -> csrf.spa().csrfTokenRepository(csrfCookie()))
			.build();
	}

	/** The page has to read this cookie, and it lives at "/", outside the default path "/api". */
	private static CookieCsrfTokenRepository csrfCookie() {
		var repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
		repository.setCookiePath("/");
		return repository;
	}

}
