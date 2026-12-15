package com.fasilkom.pengumpulmbkm.config;

import com.fasilkom.pengumpulmbkm.model.UserDetailsImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthTokenFilterTest {

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserDetailsService userDetailsService;

    @InjectMocks
    private AuthTokenFilter filter;

    private final MockHttpServletResponse response = new MockHttpServletResponse();
    private final MockFilterChain chain = new MockFilterChain();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private MockHttpServletRequest requestWithAuthHeader(String value) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (value != null) {
            request.addHeader("Authorization", value);
        }
        return request;
    }

    @Test
    void validBearerToken_setsAuthentication() throws Exception {
        UserDetailsImpl user = new UserDetailsImpl("id-1", "alice", "a@test.com", "pw",
                List.of(new SimpleGrantedAuthority("ADMIN")));
        when(jwtUtils.validateJwtToken("good")).thenReturn(true);
        when(jwtUtils.getUsernameFromJwtToken("good")).thenReturn("alice");
        when(userDetailsService.loadUserByUsername("alice")).thenReturn(user);

        filter.doFilter(requestWithAuthHeader("Bearer good"), response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertSame(user, auth.getPrincipal());
        assertEquals("ADMIN", auth.getAuthorities().iterator().next().getAuthority());
        assertNotNull(chain.getRequest());
    }

    @Test
    void missingHeader_skipsAuthentication() throws Exception {
        filter.doFilter(requestWithAuthHeader(null), response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtUtils, userDetailsService);
        assertNotNull(chain.getRequest());
    }

    @Test
    void nonBearerHeader_skipsAuthentication() throws Exception {
        filter.doFilter(requestWithAuthHeader("Basic abc"), response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtUtils);
    }

    @Test
    void invalidToken_skipsAuthentication() throws Exception {
        when(jwtUtils.validateJwtToken("bad")).thenReturn(false);

        filter.doFilter(requestWithAuthHeader("Bearer bad"), response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(userDetailsService);
        assertNotNull(chain.getRequest());
    }

    @Test
    void userLookupFails_continuesChainWithoutAuthentication() throws Exception {
        when(jwtUtils.validateJwtToken("good")).thenReturn(true);
        when(jwtUtils.getUsernameFromJwtToken("good")).thenReturn("ghost");
        when(userDetailsService.loadUserByUsername("ghost")).thenThrow(new UsernameNotFoundException("nope"));

        filter.doFilter(requestWithAuthHeader("Bearer good"), response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());
    }
}
