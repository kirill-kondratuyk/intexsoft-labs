package com.fioservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorDto(int status, String error, String message, Instant timestamp) {
        public static ErrorDto of(HttpStatus httpStatus, String message) {
            return new ErrorDto(httpStatus.value(), httpStatus.getReasonPhrase(), message, Instant.now());
        }
    }

    @ExceptionHandler(FioNormalizationException.class)
    public ResponseEntity<ErrorDto> handleFio(FioNormalizationException ex) {
        return ResponseEntity.badRequest()
                .body(ErrorDto.of(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");
        return ResponseEntity.badRequest()
                .body(ErrorDto.of(HttpStatus.BAD_REQUEST, message));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDto> handleUnreadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(ErrorDto.of(HttpStatus.BAD_REQUEST, "Malformed JSON request body"));
    }
}
