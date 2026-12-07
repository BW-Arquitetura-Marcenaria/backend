package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.ChatLogPostRequestDTO;
import br.com.bw.backend.entity.ChatbotLog;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.repository.ChatbotLogRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatLogServiceTest {

    @Test
    void register_saves_chatlog_and_links_usuario_when_found() {
        ChatbotLogRepository logRepo = mock(ChatbotLogRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);

        ChatLogService svc = new ChatLogService(logRepo, userRepo);

        var dto = new ChatLogPostRequestDTO(" insta ", "hi", "resp");

        Usuario user = new Usuario();
        user.setId(9);

        when(userRepo.findByInstagramId("insta")).thenReturn(Optional.of(user));

        svc.register(dto);

        ArgumentCaptor<ChatbotLog> captor = ArgumentCaptor.forClass(ChatbotLog.class);
        verify(logRepo).save(captor.capture());

        ChatbotLog saved = captor.getValue();
        assertEquals("insta", saved.getInstagramId());
        assertEquals("hi", saved.getMensagemUsuario());
        assertEquals("resp", saved.getRespostaIa());
        assertNotNull(saved.getCliente());
        assertEquals(9, saved.getCliente().getId());
    }
}
