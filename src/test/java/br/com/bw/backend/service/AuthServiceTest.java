package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.LoginPostRequestDTO;
import br.com.bw.backend.dto.response.AuthGetResponseDTO;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.exception.UnauthorizedException;
import br.com.bw.backend.repository.UsuarioRepository;
import br.com.bw.backend.security.JwtService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Test
    void successful_login_returns_token() {
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        var passwordEncoder = mock(org.springframework.security.crypto.password.PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);

        Usuario u = new Usuario();
        u.setId(3);
        u.setEmail("user@example.com");
        u.setSenhaHash("hash");
        u.setNome("User");
        u.setAtivo(true);

        when(userRepo.findByEmail("user@example.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("pass", "hash")).thenReturn(true);
        when(jwtService.gerar(3, "user@example.com", u.getPerfil())).thenReturn("tok");
        when(jwtService.getExpiracaoSegundos()).thenReturn(3600L);

        AuthService svc = new AuthService(userRepo, passwordEncoder, jwtService);

        AuthGetResponseDTO res = svc.login(new LoginPostRequestDTO("user@example.com", "pass"));
        assertEquals("tok", res.token());
        assertEquals("Bearer", res.tipo());
        assertEquals(3, res.usuarioId());
    }

    @Test
    void login_throws_on_invalid_credentials() {
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        var passwordEncoder = mock(org.springframework.security.crypto.password.PasswordEncoder.class);
        JwtService jwtService = mock(JwtService.class);

        when(userRepo.findByEmail("no@one.com")).thenReturn(Optional.empty());
        when(passwordEncoder.matches(any(), any())).thenReturn(false);

        AuthService svc = new AuthService(userRepo, passwordEncoder, jwtService);

        assertThrows(UnauthorizedException.class, () -> svc.login(new LoginPostRequestDTO("no@one.com", "x")));
    }
}
