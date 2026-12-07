package br.com.bw.backend.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class EntityLifecycleTest {

    @Test
    void prePersistInitializesTimestampsOnlyWhenMissing() {
        ConviteAdmin convite = new ConviteAdmin();
        convite.aoCriar();
        assertNotNull(convite.getCriadoEm());
        LocalDateTime created = LocalDateTime.of(2024, 1, 2, 3, 4);
        convite.setCriadoEm(created);
        convite.aoCriar();
        assertEquals(created, convite.getCriadoEm());

        MensagemChat mensagem = new MensagemChat();
        mensagem.aoCriar();
        assertNotNull(mensagem.getCriadoEm());
        LocalDateTime sent = LocalDateTime.of(2024, 2, 3, 4, 5);
        mensagem.setCriadoEm(sent);
        mensagem.aoCriar();
        assertEquals(sent, mensagem.getCriadoEm());
    }
}
