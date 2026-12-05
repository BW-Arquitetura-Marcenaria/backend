package br.com.bw.backend.service;

import br.com.bw.backend.repository.FluxoFinanceiroRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FluxoFinanceiroServiceTest {

    @Test
    void instantiate() {
        FluxoFinanceiroRepository repo = mock(FluxoFinanceiroRepository.class);
        FluxoFinanceiroService svc = new FluxoFinanceiroService(repo);
        assertNotNull(svc);
    }
}
