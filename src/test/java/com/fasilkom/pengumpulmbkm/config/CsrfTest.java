package com.fasilkom.pengumpulmbkm.config;

import static org.junit.jupiter.api.Assertions.assertNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import com.fasilkom.pengumpulmbkm.repository.UsersRepository;
import com.fasilkom.pengumpulmbkm.repository.RoleRepository;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.model.enumeration.ERole;
import com.fasilkom.pengumpulmbkm.model.UserDetailsImpl;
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

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JwtUtils jwtUtils;

    /** A real session cookie for a student stored in the test database. */
    private Cookie realSession() {
        Users user = usersRepository.findByUsername("csrfstudent01");
        if (user == null) {
            user = new Users("csrfstudent01", "csrf@test.local", "hash");
            user.getRoles().add(roleRepository.findByName(ERole.MAHASISWA).orElseThrow());
            user = usersRepository.save(user);
        }
        UserDetailsImpl principal = UserDetailsImpl.build(user);
        String token = jwtUtils.generateJwtToken(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        return new Cookie(AuthCookies.SESSION_COOKIE, token);
    }

    @Test
    void authenticatedCookieRequests_keepTheCsrfTokenStable() throws Exception {
        Cookie session = realSession();
        Cookie csrf = new Cookie("XSRF-TOKEN", "stable-token");

        MvcResult read = mockMvc.perform(get("/api/v1/users/me").cookie(session, csrf))
                .andExpect(status().isOk())
                .andReturn();
        assertNull(read.getResponse().getCookie("XSRF-TOKEN"), "an authenticated request must not rotate the CSRF token");

        mockMvc.perform(post("/api/v1/auth/logout").cookie(session, csrf).header("X-XSRF-TOKEN", "stable-token"))
                .andExpect(status().isOk());
    }

    @Test
    void authenticatedCookieRequestWithoutCsrfToken_isForbiddenNotUnauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/reports").cookie(realSession())
                        .param("dosenId", "d").param("judul", "j").param("periode", "p").param("laporan", "l").param("program_id", "1"))
                .andExpect(status().isForbidden());
    }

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

    @Test
    void loginWithAStaleSessionCookie_doesNotNeedCsrfToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").cookie(SESSION)
                        .contentType("application/json").content("{\"email\":\"nobody@test.local\",\"password\":\"x\"}"))
                .andExpect(status().isNotFound());
    }
}
