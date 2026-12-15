package com.fasilkom.pengumpulmbkm.config;

import org.springframework.security.web.authentication.session.NullAuthenticatedSessionStrategy;
import java.util.Set;
import org.springframework.web.util.WebUtils;
import org.springframework.http.HttpHeaders;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import com.fasilkom.pengumpulmbkm.model.enumeration.ERole;
import com.fasilkom.pengumpulmbkm.service.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;

    private final AuthEntryPointJwt unauthorizedHandler;

    private final JwtUtils jwtUtils;

    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter(jwtUtils, userDetailsService);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Lets the browser frontend (a different origin) call the API. Origins come from app.cors.allowed-origins. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-XSRF-TOKEN"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http
                .cors(Customizer.withDefaults())
                // CSRF matters only when the browser sends the session cookie automatically.
                // Clients that send "Authorization: Bearer" (Swagger, scripts) are not exposed to CSRF.
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                        .requireCsrfProtectionMatcher(SecurityConfig::usesSessionCookie)
                        // Sessions are stateless, so every cookie request counts as a fresh authentication.
                        // The default strategy would then rotate the CSRF token on each request and the
                        // token the browser just read would never match.
                        .sessionAuthenticationStrategy(new NullAuthenticatedSessionStrategy()))
                .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // /error: let rejected requests (e.g. a failed CSRF check, 403) keep their real status
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/v1/auth/**", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**").permitAll()
                        .requestMatchers("/api/v1/reports/**").hasAnyAuthority(ERole.MAHASISWA.name(), ERole.ADMIN.name())
                        .requestMatchers("/api/v1/final-projects/**").hasAnyAuthority(ERole.MAHASISWA.name(), ERole.ADMIN.name())
                        .requestMatchers("/api/v1/lecturer/**").hasAnyAuthority(ERole.DOSEN.name(), ERole.ADMIN.name())
                        .requestMatchers("/api/v1/admin/**").hasAuthority(ERole.ADMIN.name())
                        .requestMatchers("/api/v1/users/**").hasAnyAuthority(ERole.ADMIN.name(), ERole.DOSEN.name(), ERole.MAHASISWA.name())
                        .requestMatchers("/api/v1/lecturers/**").hasAnyAuthority(ERole.ADMIN.name(), ERole.DOSEN.name(), ERole.MAHASISWA.name())
                        .anyRequest().authenticated()
                );

        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
        http.addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class);

        return http.build();
    }

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    /**
     * A state-changing request authenticated by the session cookie rather than an explicit Bearer header.
     * Public auth endpoints (login, register, password reset) ignore the session, so a stale cookie
     * must not block them; logout does act on the session and stays protected.
     */
    static boolean usesSessionCookie(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        boolean publicAuth = path.startsWith("/api/v1/auth/") && !path.equals("/api/v1/auth/logout");
        return !SAFE_METHODS.contains(request.getMethod())
                && !publicAuth
                && request.getHeader(HttpHeaders.AUTHORIZATION) == null
                && WebUtils.getCookie(request, AuthCookies.SESSION_COOKIE) != null;
    }
}
