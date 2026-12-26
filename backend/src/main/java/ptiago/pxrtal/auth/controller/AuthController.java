package ptiago.pxrtal.auth.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ptiago.pxrtal.auth.dto.CurrentUser;

/** Spring Security itself answers /auth/login and /auth/logout: see SecurityConfig. */
@RestController
@RequestMapping("/auth")
class AuthController {

	@GetMapping("/me")
	CurrentUser me(Principal user) {
		return new CurrentUser(user.getName());
	}

}
