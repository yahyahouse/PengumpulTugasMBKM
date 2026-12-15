package com.fasilkom.pengumpulmbkm.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class AuthCookiesTest {

    @Test
    void sessionCookieIsHttpOnlyLaxAndLivesAsLongAsTheToken() {
        ResponseCookie cookie = new AuthCookies(true, 86_400_000).session("jwt");

        assertEquals("MBKM_SESSION", cookie.getName());
        assertEquals("jwt", cookie.getValue());
        assertTrue(cookie.isHttpOnly());
        assertTrue(cookie.isSecure());
        assertEquals("Lax", cookie.getSameSite());
        assertEquals("/", cookie.getPath());
        assertEquals(Duration.ofDays(1), cookie.getMaxAge());
    }

    @Test
    void clearedCookieExpiresImmediately() {
        ResponseCookie cookie = new AuthCookies(false, 1000).cleared();

        assertEquals("", cookie.getValue());
        assertEquals(Duration.ZERO, cookie.getMaxAge());
        assertFalse(cookie.isSecure());
    }
}
