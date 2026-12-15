package com.fasilkom.pengumpulmbkm.config;

import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import com.fasilkom.pengumpulmbkm.model.response.BaseResponse;
import com.fasilkom.pengumpulmbkm.util.ResponseUtil;
import com.yahya.commonlogger.StructuredLogger;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.logging.LogLevel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.stream.Collectors;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final StructuredLogger structuredLogger;

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<BaseResponse> handleConstraintViolationException(ConstraintViolationException e) {
        structuredLogger.newLog()
                .withLogLevel(LogLevel.ERROR)
                .onFailure(e, 0);
        return ResponseUtil.error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** Invalid @Valid request bodies are client errors: answer 400 with one "field: reason" per violation. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return ResponseUtil.error(HttpStatus.BAD_REQUEST, message);
    }

    /** Invalid @RequestParam / @PathVariable values (Spring method validation): 400 with "param: reason". */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<BaseResponse> handleHandlerMethodValidation(HandlerMethodValidationException e) {
        String message = e.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> result.getMethodParameter().getParameterName() + ": " + error.getDefaultMessage()))
                .sorted()
                .collect(Collectors.joining("; "));
        return ResponseUtil.error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<BaseResponse> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        return ResponseUtil.error(HttpStatus.PAYLOAD_TOO_LARGE, "Files are too large: the total upload limit is 20 MB");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse> handleAllExceptions(Exception e) {
        structuredLogger.newLog()
                .withLogLevel(LogLevel.ERROR)
                .onFailure(e, 0);
        return ResponseUtil.error(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error: " + e.getMessage());
    }
}
