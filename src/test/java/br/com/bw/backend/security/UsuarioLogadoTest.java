package br.com.bw.backend.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioLogadoTest {

    @BeforeEach
    void before() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void after() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void id_returns_principal_when_integer() {
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(new UsernamePasswordAuthenticationToken(Integer.valueOf(55), null));
        SecurityContextHolder.setContext(ctx);

        assertEquals(55, UsuarioLogado.id());
    }

    @Test
    void id_throws_when_not_authenticated() {
        SecurityContextHolder.clearContext();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, UsuarioLogado::id);
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void isAdmin_checks_authority() {
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(new UsernamePasswordAuthenticationToken("user", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        SecurityContextHolder.setContext(ctx);

        assertTrue(UsuarioLogado.isAdmin());

        // without admin role
        ctx.setAuthentication(new UsernamePasswordAuthenticationToken("user", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))));
        SecurityContextHolder.setContext(ctx);
        assertFalse(UsuarioLogado.isAdmin());
    }
}
