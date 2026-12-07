package br.com.bw.backend.service;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailServiceCoverageTest {

    @Test
    void sendsEscapedTeamAndClientChatAlertsWithExpectedRecipientsAndLinks() throws Exception {
        var mailSender = mock(JavaMailSender.class);
        when(mailSender.createMimeMessage())
                .thenAnswer(invocation -> new MimeMessage((jakarta.mail.Session) null));
        var service = new EmailService(mailSender);
        ReflectionTestUtils.setField(service, "remetente", "contato@bw.com");
        ReflectionTestUtils.setField(service, "nomeRemetente", "BW & Arquitetura");
        ReflectionTestUtils.setField(service, "baseUrl", "https://app.example");
        var messages = org.mockito.ArgumentCaptor.forClass(MimeMessage.class);

        service.sendNewMessageAlertToTeam("admin@example.com", "<Cliente>");
        service.sendReplyAlertToClient("client@example.com", "<Cliente>");

        verify(mailSender, times(2)).send(messages.capture());
        var teamMessage = messages.getAllValues().get(0);
        assertEquals("admin@example.com", teamMessage.getAllRecipients()[0].toString());
        assertEquals("Nova mensagem de <Cliente>", teamMessage.getSubject());
        assertTrue(teamMessage.getContent().toString().contains("&lt;Cliente&gt;"));
        assertTrue(teamMessage.getContent().toString().contains("https://app.example/admin/chat"));

        var clientMessage = messages.getAllValues().get(1);
        assertEquals("client@example.com", clientMessage.getAllRecipients()[0].toString());
        assertEquals("Você tem uma resposta da BW & Arquitetura", clientMessage.getSubject());
        assertTrue(clientMessage.getContent().toString().contains("https://app.example/chat"));
        assertTrue(clientMessage.getContent().toString().contains("BW &amp; Arquitetura"));
    }
}
