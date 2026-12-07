package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.MensagemChatPostRequestDTO;
import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.entity.MensagemChat;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.entity.enums.RemetenteChat;
import br.com.bw.backend.event.MensagemChatCriadaEvent;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.MensagemChatRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ChatServiceTest {
    private final MensagemChatRepository messages = mock(MensagemChatRepository.class);
    private final UsuarioRepository users = mock(UsuarioRepository.class);
    private final LeadInstagramRepository leads = mock(LeadInstagramRepository.class);
    private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
    private final ChatRateLimitService rateLimit = mock(ChatRateLimitService.class);
    private final ChatService service = new ChatService(messages, users, leads, events, rateLimit);
    private final Usuario client = user(1, Perfil.CLIENTE, "Ana", "Silva");
    private final Usuario admin = user(2, Perfil.ADMIN, "Admin", null);

    private static Usuario user(int id, Perfil perfil, String nome, String sobrenome) {
        Usuario user = new Usuario();
        user.setId(id);
        user.setPerfil(perfil);
        user.setNome(nome);
        user.setSobrenome(sobrenome);
        return user;
    }

    private void usersExist() {
        when(users.findById(1)).thenReturn(Optional.of(client));
        when(users.findById(2)).thenReturn(Optional.of(admin));
    }

    @Test
    void historiesAndUnreadCountsUseCorrectParticipantsAndCursor() {
        usersExist();
        LocalDateTime created = LocalDateTime.of(2026, 1, 1, 10, 0);
        MensagemChat message = MensagemChat.builder().id(8).cliente(client).remetente(RemetenteChat.ADMIN)
                .conteudo("Olá").criadoEm(created).build();
        when(messages.findByClienteIdAndIdGreaterThanOrderByIdAsc(1, 0)).thenReturn(List.of(message));
        when(messages.findByClienteIdAndIdGreaterThanOrderByIdAsc(1, 7)).thenReturn(List.of(message));
        when(messages.countByClienteIdAndRemetenteAndLidaEmIsNull(1, RemetenteChat.ADMIN)).thenReturn(3L);
        when(messages.countByRemetenteAndLidaEmIsNull(RemetenteChat.CLIENTE)).thenReturn(4L);

        assertEquals("Olá", service.getClientHistory(1, null).get(0).conteudo());
        assertEquals(8, service.getAdminHistory(2, 1, 7).get(0).id());
        assertEquals(created, service.getAdminHistory(2, 1, 7).get(0).criadoEm());
        assertEquals(3, service.getClientUnread(1).total());
        assertEquals(4, service.getAdminUnread(2).total());
        service.markAsReadByClient(1);
        service.markAsReadByAdmin(2, 1);
        verify(messages).marcarComoLidas(eq(1), eq(RemetenteChat.ADMIN), any(LocalDateTime.class));
        verify(messages).marcarComoLidas(eq(1), eq(RemetenteChat.CLIENTE), any(LocalDateTime.class));
    }

    @Test
    void sendsTrimmedMessagesAndPublishesFirstUnreadFlag() {
        usersExist();
        when(messages.save(any())).thenAnswer(invocation -> {
            MensagemChat message = invocation.getArgument(0);
            message.setId(11);
            return message;
        });
        when(messages.existsByClienteIdAndRemetenteAndLidaEmIsNull(1, RemetenteChat.ADMIN)).thenReturn(true);

        assertEquals("Oi", service.sendAsClient(1, new MensagemChatPostRequestDTO("  Oi  ")).conteudo());
        assertEquals("Resposta", service.reply(2, 1, new MensagemChatPostRequestDTO(" Resposta ")).conteudo());
        verify(rateLimit).validate(1);
        verify(rateLimit).validate(2);
        ArgumentCaptor<MensagemChat> saved = ArgumentCaptor.forClass(MensagemChat.class);
        verify(messages, times(2)).save(saved.capture());
        assertEquals(1, saved.getAllValues().get(0).getAutorId());
        assertEquals(2, saved.getAllValues().get(1).getAutorId());
        ArgumentCaptor<MensagemChatCriadaEvent> published = ArgumentCaptor.forClass(MensagemChatCriadaEvent.class);
        verify(events, times(2)).publishEvent(published.capture());
        assertTrue(published.getAllValues().get(0).primeiraNaoLida());
        assertFalse(published.getAllValues().get(1).primeiraNaoLida());
        assertEquals(RemetenteChat.ADMIN, published.getAllValues().get(1).remetente());
        assertEquals(11, published.getAllValues().get(1).mensagem().id());
    }

    @Test
    void listsConversationsWithNamesPreviewsAndUnreadCounts() {
        usersExist();
        Usuario other = user(3, Perfil.CLIENTE, "Bia", null);
        var count = mock(MensagemChatRepository.ContagemNaoLidas.class);
        when(count.getClienteId()).thenReturn(1);
        when(count.getTotal()).thenReturn(5L);
        when(messages.contarNaoLidasPorConversa(RemetenteChat.CLIENTE)).thenReturn(List.of(count));
        when(messages.findUltimaMensagemDeCadaConversa()).thenReturn(List.of(
                MensagemChat.builder().cliente(client).conteudo("x".repeat(121)).remetente(RemetenteChat.CLIENTE).build(),
                MensagemChat.builder().cliente(other).conteudo("curta").remetente(RemetenteChat.ADMIN).build()));

        var result = service.listConversations(2);
        assertEquals("Ana Silva", result.get(0).nomeCliente());
        assertEquals("x".repeat(117) + "...", result.get(0).ultimaMensagem());
        assertEquals(5, result.get(0).naoLidas());
        assertEquals("Bia", result.get(1).nomeCliente());
        assertEquals("curta", result.get(1).ultimaMensagem());
        assertEquals(0, result.get(1).naoLidas());
    }

    @Test
    void summaryReturnsLeadDataOrNotFound() {
        usersExist();
        LeadInstagram lead = new LeadInstagram();
        lead.setResumoConversa("Resumo");
        lead.setAmbiente("Cozinha");
        when(leads.findByUsuarioId(1)).thenReturn(Optional.of(lead), Optional.empty());
        var summary = service.getAttendanceSummary(2, 1);
        assertEquals("Resumo", summary.resumo());
        assertEquals("Cozinha", summary.ambiente());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.getAttendanceSummary(2, 1)).getStatusCode());
    }

    @Test
    void rejectsMissingOrWrongRoleAndInvalidConversationClient() {
        when(users.findById(1)).thenReturn(Optional.empty(), Optional.of(admin));
        assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
                () -> service.getClientHistory(1, null)).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
                () -> service.getClientHistory(1, null)).getStatusCode());
        when(users.findById(2)).thenReturn(Optional.empty(), Optional.of(client), Optional.of(admin));
        assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
                () -> service.getAdminUnread(2)).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
                () -> service.getAdminUnread(2)).getStatusCode());
        when(users.findById(3)).thenReturn(Optional.of(admin));
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.getAdminHistory(2, 3, null)).getStatusCode());
    }
}
