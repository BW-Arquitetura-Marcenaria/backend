package br.com.bw.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthFilterTest {

    @BeforeEach
    void before() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void after() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void no_header_calls_chain_and_does_not_set_auth() throws Exception {
        JwtService jwt = mock(JwtService.class);
        var filter = new JwtAuthFilter(jwt);

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn(null);

        filter.doFilter(req, res, chain);

        verify(chain, times(1)).doFilter(req, res);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void with_bearer_header_sets_authentication() throws Exception {
        JwtService jwt = mock(JwtService.class);
        var filter = new JwtAuthFilter(jwt);

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer mytoken");

        when(jwt.validar("mytoken")).thenReturn(Optional.of(new JwtService.JwtPayload(7, br.com.bw.backend.entity.enums.Perfil.CLIENTE, new Date())));

        filter.doFilter(req, res, chain);

        verify(chain, times(1)).doFilter(req, res);
        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals(7, auth.getPrincipal());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CLIENTE")));
    }
}
