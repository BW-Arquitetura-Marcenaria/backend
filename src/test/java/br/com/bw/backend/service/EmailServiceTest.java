package br.com.bw.backend.service;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailServiceTest {

    @Test
    void sendClientInvite_and_sendAdminInvite_calls_mailSender() throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage mime = new jakarta.mail.internet.MimeMessage((jakarta.mail.Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mime);

        EmailService svc = new EmailService(mailSender);
        ReflectionTestUtils.setField(svc, "remetente", "contato@bw.com");
        ReflectionTestUtils.setField(svc, "nomeRemetente", "BW Arquitetura");
        ReflectionTestUtils.setField(svc, "baseUrl", "http://localhost");
        ReflectionTestUtils.setField(svc, "expiracaoHoras", 48);

        svc.sendClientInvite("a@b.com", "Nome", "http://x", 48L);
        svc.sendAdminInvite("z@x.com", "Nome", "Empresa", "tok");

        verify(mailSender, times(2)).send(any(MimeMessage.class));
    }

    @Test
    void send_throws_on_mail_exception() throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage mime = new jakarta.mail.internet.MimeMessage((jakarta.mail.Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mime);
        doThrow(new MailException("fail"){}).when(mailSender).send(any(MimeMessage.class));

        EmailService svc = new EmailService(mailSender);
        ReflectionTestUtils.setField(svc, "remetente", "contato@bw.com");
        ReflectionTestUtils.setField(svc, "nomeRemetente", "BW Arquitetura");
        ReflectionTestUtils.setField(svc, "baseUrl", "http://localhost");
        ReflectionTestUtils.setField(svc, "expiracaoHoras", 48);
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> svc.sendClientInvite("a@b.com", "Nome", "http://x", 10L));
    }
}
