package com.thuvien.backend.exception;

import com.thuvien.backend.dto.response.ApiErrorResponse;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "LIB_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusiness(BusinessException ex) {
        return build(ex.getStatus(), ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return build(HttpStatus.BAD_REQUEST, "LIB_VALIDATION_ERROR", msg);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleIntegrity(DataIntegrityViolationException ex) {
        Throwable root = ex.getMostSpecificCause();
        return build(HttpStatus.CONFLICT, "LIB_DATA_INTEGRITY",
                root != null && root.getMessage() != null ? root.getMessage() : "Vi phạm ràng buộc dữ liệu.");
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiErrorResponse> handleSqlError(DataAccessException ex) {
        Throwable cause = ex.getMostSpecificCause();
        if (cause instanceof SQLException sqlEx) {
            int errorCode = sqlEx.getErrorCode();
            if (errorCode >= 50001 && errorCode <= 50007) {
                HttpStatus status = switch (errorCode) {
                    case 50003, 50006, 50007 -> HttpStatus.NOT_FOUND;
                    case 50005 -> HttpStatus.CONFLICT;
                    default -> HttpStatus.BAD_REQUEST;
                };
                return build(status, "LIB_" + errorCode, sqlEx.getMessage());
            }
        }
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "LIB_DB_ERROR",
                cause != null && cause.getMessage() != null ? cause.getMessage() : ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "LIB_INTERNAL_ERROR", ex.getMessage());
    }

    private ResponseEntity<ApiErrorResponse> build(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.name())
                .code(code)
                .message(message)
                .build());
    }
}

