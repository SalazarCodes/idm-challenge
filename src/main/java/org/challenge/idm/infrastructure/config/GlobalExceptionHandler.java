package org.challenge.idm.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.challenge.idm.domain.exception.DatabaseUnavailableException;
import org.challenge.idm.domain.exception.DuplicateStudentException;
import org.challenge.idm.domain.exception.InvalidStudentFilterException;
import org.challenge.idm.domain.exception.StudentNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;
import org.springframework.web.reactive.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for reactive API.
 * Intercepts domain and validation exceptions, returning structured responses.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {


    /**
     * Handles the case when attempting to save a student with duplicate ID.
     */
    @ExceptionHandler(DuplicateStudentException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleDuplicateStudent(DuplicateStudentException ex) {
        log.error("DuplicateStudentException caught: {}", ex.getMessage());
        return Mono.just(
                ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(buildError(HttpStatus.CONFLICT, ex.getMessage()))
        );
    }

    /**
     * Handles field validation errors (@Valid on RequestBody).
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleValidation(WebExchangeBindException ex) {
        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Invalid value",
                        (e1, e2) -> e1
                ));

        log.error("Validation error in request: {}", fieldErrors);

        Map<String, Object> body = Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", HttpStatus.BAD_REQUEST.value(),
                "error", "Validation Error",
                "message", "Input data is invalid",
                "details", fieldErrors
        );

        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body));
    }

    /**
     * Handles database unavailable exception (Firestore inaccessible or connection error).
     */
    @ExceptionHandler(DatabaseUnavailableException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleDatabaseUnavailable(DatabaseUnavailableException ex) {
        log.error("DatabaseUnavailableException caught: {}", ex.getMessage());
        return Mono.just(
                ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(buildError(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage()))
        );
    }

    @ExceptionHandler(StudentNotFoundException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleNotFoundStudent(StudentNotFoundException ex) {
        log.error("StudentNotFoundException caught: {}", ex.getMessage());
        return Mono.just(
                ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(buildError(HttpStatus.NOT_FOUND, ex.getMessage()))
        );
    }

    @ExceptionHandler(InvalidStudentFilterException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleInvalidFilter(InvalidStudentFilterException ex) {
        log.error("InvalidStudentFilterException caught: {}", ex.getMessage());
        return Mono.just(
                ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(buildError(HttpStatus.BAD_REQUEST, ex.getMessage()))
        );
    }

    /**
     * Handles not found routes (404) — prevents them from falling into generic handler as 500.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleNotFound(NoResourceFoundException ex) {
        log.error("Resource not found: {}", ex.getMessage());
        return Mono.just(
                ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(buildError(HttpStatus.NOT_FOUND, ex.getMessage()))
        );
    }

    /**
     * Handles any uncontrolled exception as error 500.
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleGeneric(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        return Mono.just(
                ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                                "An unexpected internal error occurred"))
        );
    }

    private Map<String, Object> buildError(HttpStatus status, String message) {
        return Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
        );
    }
}
