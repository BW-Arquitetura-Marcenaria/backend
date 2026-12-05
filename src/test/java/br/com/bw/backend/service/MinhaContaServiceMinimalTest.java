package br.com.bw.backend.service;

import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MinhaContaServiceMinimalTest {

    @Test
    void find_throws_when_no_user_logged() {
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        var passwordEncoder = mock(org.springframework.security.crypto.password.PasswordEncoder.class);
        var mapper = mock(br.com.bw.backend.mapper.MinhaContaMapper.class);

        MinhaContaService svc = new MinhaContaService(userRepo, passwordEncoder, mapper);

        // UsuarioLogado.id() will throw because SecurityContext not set; loggedInUser uses usuarioRepository.findById with that id
        // To trigger failure, mock repository to return empty and expect ResponseStatusException
        try (var ms = org.mockito.Mockito.mockStatic(br.com.bw.backend.security.UsuarioLogado.class)) {
            ms.when(br.com.bw.backend.security.UsuarioLogado::id).thenReturn(123);
            when(userRepo.findById(123)).thenReturn(java.util.Optional.empty());
            assertThrows(org.springframework.web.server.ResponseStatusException.class, svc::find);
        }
    }
}
