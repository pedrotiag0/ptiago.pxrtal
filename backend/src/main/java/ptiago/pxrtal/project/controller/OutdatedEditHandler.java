package ptiago.pxrtal.project.controller;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class OutdatedEditHandler {

	@ExceptionHandler
	ProblemDetail outdated(OptimisticLockingFailureException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.PRECONDITION_FAILED, "Someone else changed this first");
	}

}
