package com.example.producerusers.exception;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import com.example.producerusers.observability.CorrelationId;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setType(URI.create("https://example.com/problems/validation-error"));
        problem.setTitle("Validation error");
        problem.setDetail("Request non valida");
        problem.setProperty("code", "VALIDATION_ERROR");
        problem.setProperty("correlationId", CorrelationId.current());

        Map<String, String> fields = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fields.put(error.getField(), error.getDefaultMessage()));
        problem.setProperty("fields", fields);
        return problem;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setType(URI.create("https://example.com/problems/validation-error"));
        problem.setTitle("Validation error");
        problem.setDetail(ex.getMessage());
        problem.setProperty("code", "VALIDATION_ERROR");
        problem.setProperty("correlationId", CorrelationId.current());
        return problem;
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleGeneric(Exception ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        problem.setType(URI.create("https://example.com/problems/internal-error"));
        problem.setTitle("Internal server error");
        problem.setDetail("Errore durante la pubblicazione dell'evento Kafka");
        problem.setProperty("code", "EVENT_PUBLISH_ERROR");
        problem.setProperty("correlationId", CorrelationId.current());
        return problem;
    }
}
