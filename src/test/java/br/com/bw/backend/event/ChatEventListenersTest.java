package br.com.bw.backend.event;

import br.com.bw.backend.dto.response.MensagemChatGetResponseDTO;
import br.com.bw.backend.dto.response.MensagemChatTempoRealResponseDTO;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.entity.enums.RemetenteChat;
import br.com.bw.backend.repository.UsuarioRepository;
import br.com.bw.backend.service.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatEventListenersTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private SimpMessagingTemplate messagingTemplate;
    @InjectMocks
    private ChatNotificacaoListener notificacaoListener;
    @InjectMocks
    private ChatTempoRealListener tempoRealListener;

    @Test
    void notificationListenerSkipsReadMessagesAndMissingClients() {
        MensagemChatCriadaEvent readMessage = event(false, RemetenteChat.CLIENTE);
        notificacaoListener.onMessageCreated(readMessage);
        verifyNoInteractions(usuarioRepository, emailService);

        when(usuarioRepository.findById(1)).thenReturn(Optional.empty());
        notificacaoListener.onMessageCreated(event(true, RemetenteChat.CLIENTE));
        verify(usuarioRepository).findById(1);
        verifyNoInteractions(emailService);
    }

    @Test
    void notificationListenerAlertsTeamAndContinuesAfterAnEmailFailure() {
        Usuario client = usuario("Ana", null, "ana@example.com");
        Usuario firstAdmin = usuario("Admin", "Um", "admin1@example.com");
        Usuario secondAdmin = usuario("Admin", "Dois", "admin2@example.com");
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(client));
        when(usuarioRepository.findByPerfilAndAtivoTrue(Perfil.ADMIN))
                .thenReturn(List.of(firstAdmin, secondAdmin));
        doThrow(new IllegalStateException("mail unavailable"))
                .when(emailService).sendNewMessageAlertToTeam("admin1@example.com", "Ana");

        notificacaoListener.onMessageCreated(event(true, RemetenteChat.CLIENTE));

        verify(emailService).sendNewMessageAlertToTeam("admin1@example.com", "Ana");
        verify(emailService).sendNewMessageAlertToTeam("admin2@example.com", "Ana");
    }

    @Test
    void notificationListenerAlertsClientAndIgnoresDeliveryFailure() {
        Usuario client = usuario("Ana", "Silva", "ana@example.com");
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(client));
        doThrow(new IllegalStateException("mail unavailable"))
                .when(emailService).sendReplyAlertToClient("ana@example.com", "Ana");

        notificacaoListener.onMessageCreated(event(true, RemetenteChat.ADMIN));

        verify(emailService).sendReplyAlertToClient("ana@example.com", "Ana");
        verify(usuarioRepository, never()).findByPerfilAndAtivoTrue(any());
    }

    @Test
    void realTimeListenerPublishesToBothDestinationsAndHandlesDeliveryFailure() {
        MensagemChatCriadaEvent event = event(true, RemetenteChat.CLIENTE);

        tempoRealListener.onMessageCreated(event);

        verify(messagingTemplate).convertAndSendToUser(
                eq("1"), eq("/queue/chat"), any());
        verify(messagingTemplate).convertAndSend(
                eq("/topic/admin/chat"), any(MensagemChatTempoRealResponseDTO.class));

        org.mockito.Mockito.reset(messagingTemplate);
        doThrow(new IllegalStateException("websocket unavailable"))
                .when(messagingTemplate).convertAndSendToUser(eq("1"), eq("/queue/chat"), any());

        tempoRealListener.onMessageCreated(event);

        verify(messagingTemplate).convertAndSendToUser(eq("1"), eq("/queue/chat"), any());
        verify(messagingTemplate, never()).convertAndSend(
                eq("/topic/admin/chat"), any(MensagemChatTempoRealResponseDTO.class));
    }

    private static MensagemChatCriadaEvent event(boolean primeiraNaoLida, RemetenteChat remetente) {
        return new MensagemChatCriadaEvent(1, remetente, primeiraNaoLida,
                new MensagemChatGetResponseDTO(10, remetente, "hello", LocalDateTime.now()));
    }

    private static Usuario usuario(String nome, String sobrenome, String email) {
        return Usuario.builder().nome(nome).sobrenome(sobrenome).email(email).build();
    }
}
