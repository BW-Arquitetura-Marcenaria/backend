package br.com.bw.backend.event;

import br.com.bw.backend.dto.response.MensagemChatGetResponseDTO;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.entity.enums.RemetenteChat;
import br.com.bw.backend.repository.UsuarioRepository;
import br.com.bw.backend.service.EmailService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

class ChatNotificacaoSuccessCoverageTest {

    @Test
    void sendsReplyToClientAndTeamAlertsForTheFirstUnreadMessage() {
        UsuarioRepository users = mock(UsuarioRepository.class);
        EmailService email = mock(EmailService.class);
        ChatNotificacaoListener listener = new ChatNotificacaoListener(users, email);
        Usuario client = Usuario.builder().id(4).nome(" Ana ").sobrenome(null)
                .email("ana@example.com").build();
        Usuario clientWithSurname = Usuario.builder().id(5).nome("Bia").sobrenome("Lima")
                .email("bia@example.com").build();
        Usuario admin = Usuario.builder().id(7).email("admin@example.com").build();
        when(users.findById(4)).thenReturn(Optional.of(client));
        when(users.findById(5)).thenReturn(Optional.of(clientWithSurname));
        when(users.findByPerfilAndAtivoTrue(Perfil.ADMIN)).thenReturn(List.of(admin));

        listener.onMessageCreated(event(4, RemetenteChat.ADMIN));
        listener.onMessageCreated(event(4, RemetenteChat.CLIENTE));
        listener.onMessageCreated(event(5, RemetenteChat.CLIENTE));

        verify(email).sendReplyAlertToClient("ana@example.com", " Ana ");
        verify(email).sendNewMessageAlertToTeam("admin@example.com", "Ana");
        verify(email).sendNewMessageAlertToTeam("admin@example.com", "Bia Lima");
    }

    private static MensagemChatCriadaEvent event(Integer clientId, RemetenteChat sender) {
        return new MensagemChatCriadaEvent(clientId, sender, true,
                new MensagemChatGetResponseDTO(1, sender, "Oi", LocalDateTime.now()));
    }
}
