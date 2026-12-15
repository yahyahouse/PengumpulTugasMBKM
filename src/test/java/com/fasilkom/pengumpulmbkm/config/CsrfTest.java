package com.fasilkom.pengumpulmbkm.config;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** CSRF is enforced only for state-changing requests that ride on the session cookie. */
@SpringBootTest
@AutoConfigureMockMvc
class CsrfTest {

    private static final Cookie SESSION = new Cookie(AuthCookies.SESSION_COOKIE, "any-token");

    @Autowired
    private MockMvc mockMvc;

    @Test
    void cookieRequestWithoutCsrfToken_isRejected() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout").cookie(SESSION))
                .andExpect(status().isForbidden());
    }

    @Test
    void cookieRequestWithMatchingCsrfToken_isAccepted() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(SESSION, new Cookie("XSRF-TOKEN", "abc123"))
                        .header("X-XSRF-TOKEN", "abc123"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("Max-Age=0")));
    }

    @Test
    void cookieRequestWithWrongCsrfToken_isRejected() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(SESSION, new Cookie("XSRF-TOKEN", "abc123"))
                        .header("X-XSRF-TOKEN", "forged"))
                .andExpect(status().isForbidden());
    }

    @Test
    void bearerRequest_doesNotNeedCsrfToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout").cookie(SESSION).header(HttpHeaders.AUTHORIZATION, "Bearer x"))
                .andExpect(status().isOk());
    }

    @Test
    void requestWithoutSessionCookie_doesNotNeedCsrfToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")).andExpect(status().isOk());
    }

    @Test
    void anyResponseHandsOutTheCsrfCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs")).andReturn();

        assertNotNull(result.getResponse().getCookie("XSRF-TOKEN"));
    }
}
