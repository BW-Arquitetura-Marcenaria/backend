package br.com.bw.backend.service;

import br.com.bw.backend.entity.EstadoOAuthGoogle;
import br.com.bw.backend.repository.EstadoOAuthGoogleRepository;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EstadoOAuthGoogleServiceTest {

    @Test
    void generateRandomValue_and_createState_and_consume() {
        var repo = mock(EstadoOAuthGoogleRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var svc = new EstadoOAuthGoogleService(repo);

        String v = svc.generateRandomValue();
        assertNotNull(v);

        EstadoOAuthGoogle saved = svc.createState("estado", "vinculo");
        assertNotNull(saved);
        verify(repo).save(any());

        when(repo.consumirSeValido(any(), any(), any(), any())).thenReturn(1);
        assertTrue(svc.consumeState("e", "v"));
    }
}
