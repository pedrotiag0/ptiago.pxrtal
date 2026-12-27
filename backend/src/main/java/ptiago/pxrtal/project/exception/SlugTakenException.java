package ptiago.pxrtal.project.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public class SlugTakenException extends ErrorResponseException {

	public SlugTakenException() {
		super(HttpStatus.CONFLICT);
	}

}
