package com.fasilkom.pengumpulmbkm.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * The browser session cookie that carries the JWT. HttpOnly keeps it away from page scripts (XSS);
 * SameSite=Lax plus the CSRF token in SecurityConfig protects state-changing requests.
 */
@Component
public class AuthCookies {

    public static final String SESSION_COOKIE = "MBKM_SESSION";

    private final boolean secure;
    private final Duration lifetime;

    public AuthCookies(@Value("${app.auth.cookie-secure:false}") boolean secure,
                       @Value("${jwtExpirationMs}") long expirationMs) {
        this.secure = secure;
        this.lifetime = Duration.ofMillis(expirationMs);
    }

    public ResponseCookie session(String token) {
        return base(token).maxAge(lifetime).build();
    }

    public ResponseCookie cleared() {
        return base("").maxAge(Duration.ZERO).build();
    }

    private ResponseCookie.ResponseCookieBuilder base(String value) {
        return ResponseCookie.from(SESSION_COOKIE, value).httpOnly(true).secure(secure).sameSite("Lax").path("/");
    }
}
