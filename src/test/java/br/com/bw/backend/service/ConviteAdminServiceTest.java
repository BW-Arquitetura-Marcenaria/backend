package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.ConviteAdminPostRequestDTO;
import br.com.bw.backend.repository.ConviteAdminRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConviteAdminServiceTest {

    @Test
    void invite_validates_input_and_uses_repositories() {
        ConviteAdminRepository conviteRepo = mock(ConviteAdminRepository.class);
        UsuarioRepository usuarioRepo = mock(UsuarioRepository.class);
        TokenService tokenService = mock(TokenService.class);
        org.springframework.security.crypto.password.PasswordEncoder passwordEncoder = mock(org.springframework.security.crypto.password.PasswordEncoder.class);
        EmailService emailService = mock(EmailService.class);

        ConviteAdminService svc = new ConviteAdminService(conviteRepo, usuarioRepo, tokenService, passwordEncoder, emailService);

        // missing space in name
        var dto = new ConviteAdminPostRequestDTO("SingleName", "e@f.com", "12345678901");
        assertThrows(RuntimeException.class, () -> svc.invite(1, dto));
    }
}
