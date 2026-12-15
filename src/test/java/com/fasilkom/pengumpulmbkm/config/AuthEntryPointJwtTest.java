package com.fasilkom.pengumpulmbkm.config;

import com.yahya.commonlogger.StructuredLogger;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class AuthEntryPointJwtTest {

    @Test
    void commence_writesUnauthorizedJson() throws Exception {
        StructuredLogger logger = mock(StructuredLogger.class, Answers.RETURNS_DEEP_STUBS);
        AuthEntryPointJwt entryPoint = new AuthEntryPointJwt(logger);
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(new MockHttpServletRequest(), response, new BadCredentialsException("Bad credentials"));

        assertEquals(401, response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());
        String body = response.getContentAsString();
        assertTrue(body.contains("\"status\":\"401\""), body);
        assertTrue(body.contains("\"message\":\"Bad credentials\""), body);
    }
}
