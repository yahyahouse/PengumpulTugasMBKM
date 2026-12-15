package com.fasilkom.pengumpulmbkm.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.DefaultCsrfToken;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

class CsrfCookieFilterTest {

    @Test
    void loadsTheDeferredTokenSoItsCookieIsWritten() throws Exception {
        CsrfToken token = spy(new DefaultCsrfToken("X-XSRF-TOKEN", "_csrf", "abc"));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(CsrfToken.class.getName(), token);
        MockFilterChain chain = new MockFilterChain();

        new CsrfCookieFilter().doFilter(request, new MockHttpServletResponse(), chain);

        verify(token).getToken();
        assertNotNull(chain.getRequest());
    }

    @Test
    void passesThroughWhenThereIsNoToken() throws Exception {
        MockFilterChain chain = new MockFilterChain();

        new CsrfCookieFilter().doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), chain);

        assertNotNull(chain.getRequest());
    }
}
