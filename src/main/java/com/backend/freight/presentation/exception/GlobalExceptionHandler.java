package com.backend.freight.presentation.exception;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.backend.freight.application.order.dto.ExceptionErrorResponse;
import com.backend.freight.application.order.dto.FieldValidationErrorResponse;
import com.backend.freight.application.order.dto.ValidationErrorResponse;
import com.backend.freight.domain.order.exception.BusinessException;
import com.backend.freight.domain.order.exception.ForbiddenActionException;
import com.backend.freight.domain.order.exception.InvalidStateException;
import com.backend.freight.domain.order.exception.OrderNotFoundException;
import com.backend.freight.domain.user.exception.DuplicateEmailException;
import com.backend.freight.domain.user.exception.InvalidCredentialsException;
import com.backend.freight.domain.user.exception.TooManyAttemptsException;
import com.backend.freight.domain.user.exception.UserNotFoundException;

// Estende a base do Spring para que erros de pedido (JSON inválido, método errado, etc.) não virem 500
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private static ResponseEntity<ExceptionErrorResponse> error(HttpStatus status, String code, String message) {
		return ResponseEntity.status(status).body(new ExceptionErrorResponse(code, message, Instant.now()));
	}

	@ExceptionHandler(OrderNotFoundException.class)
	public ResponseEntity<ExceptionErrorResponse> handleOrderNotFound(OrderNotFoundException e) {
		return error(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", e.getMessage());
	}

	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ExceptionErrorResponse> handleUserNotFound(UserNotFoundException e) {
		return error(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", e.getMessage());
	}

	@ExceptionHandler(InvalidStateException.class)
	public ResponseEntity<ExceptionErrorResponse> handleInvalidState(InvalidStateException e) {
		log.warn("Estado inválido: {}", e.getMessage());
		return error(HttpStatus.CONFLICT, "INVALID_STATE", e.getMessage());
	}

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ExceptionErrorResponse> handleBusiness(BusinessException e) {
		log.warn("Pedido inválido: {}", e.getMessage());
		return error(HttpStatus.BAD_REQUEST, "BAD_REQUEST", e.getMessage());
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ExceptionErrorResponse> handleInvalidCredentials(InvalidCredentialsException e) {
		log.warn("Credenciais inválidas");
		return error(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIAL", e.getMessage());
	}

	@ExceptionHandler(TooManyAttemptsException.class)
	public ResponseEntity<ExceptionErrorResponse> handleTooManyAttempts(TooManyAttemptsException e) {
		log.warn("Limite de tentativas de login atingido");
		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
				.header(HttpHeaders.RETRY_AFTER, "900")
				.body(new ExceptionErrorResponse("TOO_MANY_ATTEMPTS", e.getMessage(), Instant.now()));
	}

	@ExceptionHandler(DuplicateEmailException.class)
	public ResponseEntity<ExceptionErrorResponse> handleDuplicateEmail(DuplicateEmailException e) {
		return error(HttpStatus.CONFLICT, "DUPLICATED_EMAIL", e.getMessage());
	}

	@ExceptionHandler(ForbiddenActionException.class)
	public ResponseEntity<ExceptionErrorResponse> handleForbiddenAction(ForbiddenActionException e) {
		return error(HttpStatus.FORBIDDEN, "ACCESS_DENIED", e.getMessage());
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ExceptionErrorResponse> handleAccessDenied(AccessDeniedException e) {
		return error(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Sem permissão");
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ExceptionErrorResponse> handleAuthentication(AuthenticationException e) {
		return error(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Autenticação necessária");
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ExceptionErrorResponse> handleDataIntegrity(DataIntegrityViolationException e) {
		log.warn("Violação de integridade dos dados", e);
		return error(HttpStatus.CONFLICT, "CONFLICT", "Os dados entram em conflito com registos existentes");
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ExceptionErrorResponse> handleGeneric(Exception e) {
		// ficheiro acima do limite do multipart
		if (e instanceof MaxUploadSizeExceededException) {
			return error(HttpStatus.PAYLOAD_TOO_LARGE, "PAYLOAD_TOO_LARGE", "Ficheiro demasiado grande");
		}
		log.error("Erro interno", e);
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Ocorreu um erro inesperado");
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
			MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

		log.warn("Erro de validação: {}", e.getBindingResult().getErrorCount());

		List<FieldValidationErrorResponse> fields = e.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(f -> new FieldValidationErrorResponse(f.getField(), f.getDefaultMessage()))
				.toList();

		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(new ValidationErrorResponse("VALIDATION_ERROR", fields, Instant.now()));
	}

	// formato único para os restantes erros de pedido tratados pelo Spring
	@Override
	protected ResponseEntity<Object> handleExceptionInternal(
			Exception e, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {

		HttpStatus status = HttpStatus.resolve(statusCode.value());
		String code = status != null ? status.name() : "ERROR";

		String message = switch (statusCode.value()) {
			case 400 -> "Pedido inválido";
			case 404 -> "Recurso não encontrado";
			case 405 -> "Método não permitido";
			case 406 -> "Formato de resposta não suportado";
			case 413 -> "Ficheiro demasiado grande";
			case 415 -> "Tipo de conteúdo não suportado";
			default -> statusCode.is5xxServerError() ? "Ocorreu um erro inesperado" : "Pedido não processado";
		};

		return ResponseEntity.status(statusCode)
				.headers(headers)
				.body(new ExceptionErrorResponse(code, message, Instant.now()));
	}

}
