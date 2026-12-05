package br.com.bw.backend.service;

import br.com.bw.backend.repository.CalendarioRepository;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class CalendarioServiceTest {

    @Test
    void instantiate_and_has_repository() {
        CalendarioRepository repo = mock(CalendarioRepository.class);
        CalendarioService svc = new CalendarioService(repo);
        assertNotNull(svc);
    }
}
