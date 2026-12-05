package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.ClienteConvitePostRequestDTO;
import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClienteConviteServiceTest {

    @Test
    void invite_throws_when_email_already_registered() {
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        TokenService tokenService = mock(TokenService.class);
        EmailService emailService = mock(EmailService.class);

        when(userRepo.existsByEmail("a@b.com")).thenReturn(true);

        ClienteConviteService svc = new ClienteConviteService(leadRepo, userRepo, tokenService, emailService);

        var dto = new ClienteConvitePostRequestDTO("Nome","a@b.com", null, null);
        assertThrows(RuntimeException.class, () -> svc.invite(1, dto));
    }

    @Test
    void invite_saves_and_sends_email_when_new_lead() {
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        TokenService tokenService = mock(TokenService.class);
        EmailService emailService = mock(EmailService.class);

        when(userRepo.existsByEmail("c@d.com")).thenReturn(false);
        when(leadRepo.findByEmail("c@d.com")).thenReturn(Optional.empty());
        when(tokenService.generate()).thenReturn("tok");

        ClienteConviteService svc = new ClienteConviteService(leadRepo, userRepo, tokenService, emailService);
        var dto = new ClienteConvitePostRequestDTO("Nome","c@d.com", null, null);

        svc.invite(2, dto);

        verify(leadRepo).save(any());
        verify(emailService).sendClientInvite(eq("c@d.com"), any(), contains("/cadastro?token="), anyLong());
    }
}
