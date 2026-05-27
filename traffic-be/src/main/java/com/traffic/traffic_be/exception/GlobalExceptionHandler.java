package com.traffic.traffic_be.exception;

import com.traffic.traffic_be.dto.Response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
/** Mo ta vai tro cua GlobalExceptionHandler trong module hien tai. */
public class GlobalExceptionHandler {
    @ExceptionHandler(RuntimeException.class)
    /** Xu ly nghiep vu cua ham handleRuntimeException. */
    public ResponseEntity<ApiResponse<Object>> handleRuntimeException(RuntimeException ex) {
        return new ResponseEntity<>(ApiResponse.error(ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    /** Xu ly nghiep vu cua ham handleValidationException. */
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();

        return new ResponseEntity<>(ApiResponse.error("Dữ liệu không hợp lệ: " + errors), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    /** Xu ly nghiep vu cua ham handleGlobalException. */
    public ResponseEntity<ApiResponse<Object>> handleGlobalException(Exception ex) {
        return new ResponseEntity<>(ApiResponse.error("Đã xảy ra lỗi máy chủ"), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
