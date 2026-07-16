package com.example.vocabulary.common.error;

import com.example.vocabulary.vocabulary.application.VocabularyItemConflictException;
import com.example.vocabulary.vocabulary.application.VocabularyItemNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validation(MethodArgumentNotValidException exception, HttpServletRequest request) {
        List<ApiError.FieldError> fields = exception.getBindingResult().getFieldErrors().stream()
            .map(error -> new ApiError.FieldError(error.getField(), error.getDefaultMessage()))
            .toList();
        return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed", request, fields);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiError> typeMismatch(MethodArgumentTypeMismatchException exception, HttpServletRequest request) {
        String code = "termType".equals(exception.getName()) ? "INVALID_TERM_TYPE"
            : "rating".equals(exception.getName()) && request.getRequestURI().startsWith("/api/reviews/") ? "INVALID_REVIEW_RATING"
            : "VALIDATION_ERROR";
        return response(HttpStatus.BAD_REQUEST, code, "Invalid request parameter", request,
            List.of(new ApiError.FieldError(exception.getName(), "invalid value")));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException exception, HttpServletRequest request) {
        String code = request.getRequestURI().startsWith("/api/reviews/") ? "INVALID_REVIEW_RATING" : "VALIDATION_ERROR";
        return response(HttpStatus.BAD_REQUEST, code, "Invalid request body", request, List.of());
    }

    @ExceptionHandler(VocabularyItemNotFoundException.class)
    ResponseEntity<ApiError> notFound(VocabularyItemNotFoundException exception, HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, "VOCABULARY_ITEM_NOT_FOUND", exception.getMessage(), request, List.of());
    }

    @ExceptionHandler(VocabularyItemConflictException.class)
    ResponseEntity<ApiError> conflict(VocabularyItemConflictException exception, HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "VOCABULARY_ITEM_CONFLICT", exception.getMessage(), request, List.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiError> illegalArgument(IllegalArgumentException exception, HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", exception.getMessage(), request, List.of());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> internal(Exception exception, HttpServletRequest request) {
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "An unexpected error occurred", request, List.of());
    }

    private ResponseEntity<ApiError> response(HttpStatus status, String code, String message,
                                               HttpServletRequest request, List<ApiError.FieldError> fieldErrors) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now(), status.value(), code, message,
            request.getRequestURI(), (String) request.getAttribute(RequestIdFilter.ATTRIBUTE), fieldErrors));
    }
}
