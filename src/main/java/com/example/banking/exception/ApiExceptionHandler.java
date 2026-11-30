package com.example.banking.exception;

import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(CustomerNotFoundException.class)
	public ResponseEntity<Map<String, String>> notFound(CustomerNotFoundException e) {
		return error(HttpStatus.NOT_FOUND, "CUSTOMER_NOT_FOUND", e.getMessage());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, String>> conflict(DataIntegrityViolationException ex) {

		return error(HttpStatus.CONFLICT, "CONSTRAINT_VIOLATION", "The request violates a database constraint");
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> invalid(MethodArgumentNotValidException ex) {

		String message = ex.getBindingResult().getFieldErrors().stream().findFirst()
				.map(e -> e.getField() + ": " + e.getDefaultMessage()).orElse("Invalid request");

		return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
	}
	
	@ExceptionHandler(AccountNotFoundException.class)
	public ResponseEntity<Map<String, String>> accountNotFound(AccountNotFoundException e) {
		return error(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", e.getMessage());
	}
	
	@ExceptionHandler(CustomerNotActiveException.class)
	public ResponseEntity<Map<String, String>> customerNotActive(CustomerNotActiveException e) {
		return error(HttpStatus.UNPROCESSABLE_CONTENT, "CUSTOMER_NOT_ACTIVE", e.getMessage());
	}
	
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, String>> handleInvalidRequest(HttpMessageNotReadableException e) {
		return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST_BODY", "Invalid request body or unsupported field type");
	}

	private ResponseEntity<Map<String, String>> error(HttpStatusCode status, String code, String msg) {

		return ResponseEntity.status(status).body(Map.of("code", code, "message", msg));

	}

}
