package com.fasilkom.pengumpulmbkm.config;

import com.fasilkom.pengumpulmbkm.model.response.BaseResponse;
import com.yahya.commonlogger.StructuredLogger;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler(mock(StructuredLogger.class, Answers.RETURNS_DEEP_STUBS));

    @Test
    void constraintViolation_returnsBadRequest() {
        ResponseEntity<BaseResponse> response =
                handler.handleConstraintViolationException(new ConstraintViolationException("npm too short", Collections.emptySet()));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("npm too short", response.getBody().getTransaction().getMessage());
    }

    @Test
    void anyException_returnsInternalServerError() {
        ResponseEntity<BaseResponse> response = handler.handleAllExceptions(new IllegalStateException("boom"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Internal Server Error: boom", response.getBody().getTransaction().getMessage());
    }
}
