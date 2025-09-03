package andalos.starter.adapter.webapi;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import andalos.starter.domain.user.DuplicateEmailException;

// ResponseEntityExceptionHandler 기본적으로 상속할 것.
// ProblemDetail -> Spring 6.0 에 추가
@ControllerAdvice
public class ApiControllerAdvice extends ResponseEntityExceptionHandler {
	@ExceptionHandler(Exception.class)
	public ProblemDetail handleException(Exception ex) {
		return getProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex);
	}

	@ExceptionHandler({DuplicateEmailException.class})
	public ProblemDetail handleDuplicateEmailException(DuplicateEmailException e) {
		return getProblemDetail(HttpStatus.CONFLICT, e);
	}

	@ExceptionHandler({IllegalArgumentException.class})
	public ProblemDetail handleIllegalArgumentException(IllegalArgumentException e) {
		return getProblemDetail(HttpStatus.BAD_REQUEST, e);
	}

	@ExceptionHandler({AccessDeniedException.class})
	public ProblemDetail handleAccessDeniedException(AccessDeniedException e) {
		return getProblemDetail(HttpStatus.FORBIDDEN, e);
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
		MethodArgumentNotValidException ex,
		HttpHeaders headers,
		HttpStatusCode status,
		WebRequest request) {

		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
			HttpStatus.BAD_REQUEST, "Validation failed");

		List<Map<String, String>> errors = ex.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(err -> Map.of(
				"field", err.getField(),
				"message", String.valueOf(err.getDefaultMessage())
			))
			.toList();

		problemDetail.setProperty("detail",
			"[" + errors.getFirst().get("field") + "] : " + errors.getFirst().get("message"));
		problemDetail.setProperty("timestamp", LocalDateTime.now());
		problemDetail.setProperty("exception", ex.getClass().getSimpleName());

		return ResponseEntity.badRequest().body(problemDetail);
	}

	private static ProblemDetail getProblemDetail(HttpStatus status, Exception ex) {

		// ProblemDetail - RFC9457 에 정의되어 있음.
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
		problemDetail.setProperty("timestamp", LocalDateTime.now());
		problemDetail.setProperty("exception", ex.getClass().getSimpleName());

		System.out.println(problemDetail);
		return problemDetail;
	}

}
