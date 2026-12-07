package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.AssistenteMensagemPostRequestDTO;
import br.com.bw.backend.dto.response.AssistenteHistoricoGetResponseDTO;
import br.com.bw.backend.entity.ChatbotLog;
import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.EtapaFunil;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import br.com.bw.backend.repository.ChatbotLogRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AssistenteServiceTest {

    @Test
    void findHistory_rejects_missing_or_non_client_user() {
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        AssistenteService svc = new AssistenteService(userRepo, mock(LeadInstagramRepository.class),
                mock(ChatbotLogRepository.class), mock(N8nAssistenteService.class));

        when(userRepo.findById(1)).thenReturn(Optional.empty());
        Usuario admin = new Usuario();
        admin.setPerfil(Perfil.ADMIN);
        when(userRepo.findById(2)).thenReturn(Optional.of(admin));

        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> svc.findHistory(1)).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> svc.findHistory(2)).getStatusCode());
    }

    @Test
    void sendMessage_saves_log_and_moves_stage() {
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        ChatbotLogRepository logRepo = mock(ChatbotLogRepository.class);
        N8nAssistenteService n8n = mock(N8nAssistenteService.class);

        Usuario u = new Usuario();
        u.setId(5);
        u.setPerfil(Perfil.CLIENTE);
        u.setNome("Joao");
        u.setEmail("j@e.com");
        u.setEtapaFunil(EtapaFunil.NOVO_LEAD);

        when(userRepo.findById(5)).thenReturn(Optional.of(u));
        when(n8n.send(eq(5), any(), any(), eq("oi"))).thenReturn(new N8nAssistenteService.Resposta("resp", true));

        AssistenteService svc = new AssistenteService(userRepo, leadRepo, logRepo, n8n);

        var resp = svc.sendMessage(5, new AssistenteMensagemPostRequestDTO("oi"));

        assertEquals("resp", resp.resposta());
        verify(logRepo).save(any(ChatbotLog.class));
        verify(userRepo).save(any(Usuario.class));
    }

    @Test
    void findHistory_builds_messages_and_concluded_flag() {
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        ChatbotLogRepository logRepo = mock(ChatbotLogRepository.class);
        N8nAssistenteService n8n = mock(N8nAssistenteService.class);

        Usuario u = new Usuario();
        u.setId(6);
        u.setPerfil(Perfil.CLIENTE);

        ChatbotLog log = new ChatbotLog();
        log.setCliente(u);
        log.setMensagemUsuario("m1");
        log.setRespostaIa("r1");
        log.setDataInteracao(LocalDateTime.now());

        when(userRepo.findById(6)).thenReturn(Optional.of(u));
        when(logRepo.findByClienteIdOrderByDataInteracaoAscIdAsc(6)).thenReturn(List.of(log));
        when(leadRepo.findByUsuarioId(6)).thenReturn(Optional.of(new LeadInstagram()));

        AssistenteService svc = new AssistenteService(userRepo, leadRepo, logRepo, n8n);

        AssistenteHistoricoGetResponseDTO history = svc.findHistory(6);
        assertNotNull(history);
        assertFalse(history.concluido());
        assertEquals(2, history.mensagens().size());
    }

}
