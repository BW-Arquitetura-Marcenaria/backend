package br.com.bw.backend.service;

import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.MensagemChatRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatServiceMinimalTest {

    @Test
    void markAsReadByClient_calls_repository() {
        MensagemChatRepository msgRepo = mock(MensagemChatRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        ApplicationEventPublisher pub = mock(ApplicationEventPublisher.class);
        ChatRateLimitService rate = mock(ChatRateLimitService.class);

        ChatService svc = new ChatService(msgRepo, userRepo, leadRepo, pub, rate);

        Usuario u = new Usuario();
        u.setId(8);
        u.setPerfil(Perfil.CLIENTE);

        when(userRepo.findById(8)).thenReturn(Optional.of(u));

        svc.markAsReadByClient(8);
        verify(msgRepo).marcarComoLidas(eq(8), any(), any());
    }

    @Test
    void getClientUnread_returns_count() {
        MensagemChatRepository msgRepo = mock(MensagemChatRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        ApplicationEventPublisher pub = mock(ApplicationEventPublisher.class);
        ChatRateLimitService rate = mock(ChatRateLimitService.class);

        ChatService svc = new ChatService(msgRepo, userRepo, leadRepo, pub, rate);

        Usuario u = new Usuario();
        u.setId(9);
        u.setPerfil(Perfil.CLIENTE);

        when(userRepo.findById(9)).thenReturn(Optional.of(u));
        when(msgRepo.countByClienteIdAndRemetenteAndLidaEmIsNull(9, null)).thenReturn(5L);

        var res = svc.getClientUnread(9);
        assertNotNull(res);
    }
}
