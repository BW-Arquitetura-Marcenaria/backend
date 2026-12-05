package br.com.bw.backend.service;

import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClienteIntegracaoServiceTest {

    @Test
    void findByInstagram_returns_flag() {
        UsuarioRepository repo = mock(UsuarioRepository.class);
        when(repo.existsByInstagramId("i1")).thenReturn(true);

        ClienteIntegracaoService svc = new ClienteIntegracaoService(repo);
        var res = svc.findByInstagram("i1");
        assertNotNull(res);
        assertTrue(res.cadastrado());
    }
}
