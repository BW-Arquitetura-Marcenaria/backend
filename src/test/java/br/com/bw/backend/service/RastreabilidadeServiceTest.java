package br.com.bw.backend.service;

import br.com.bw.backend.entity.Projeto;
import br.com.bw.backend.entity.Rastreabilidade;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.repository.ProjetoRepository;
import br.com.bw.backend.repository.RastreabilidadeRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RastreabilidadeServiceTest {

    @Test
    void save_throws_when_invalid() {
        var repo = mock(RastreabilidadeRepository.class);
        var proj = mock(ProjetoRepository.class);
        var svc = new RastreabilidadeService(repo, proj);

        Rastreabilidade r = new Rastreabilidade();
        r.setProjeto(null);
        assertThrows(BusinessValidationException.class, () -> svc.save(r));
    }

    @Test
    void delete_throws_when_not_found() {
        var repo = mock(RastreabilidadeRepository.class);
        var proj = mock(ProjetoRepository.class);
        when(repo.existsById(1)).thenReturn(false);
        var svc = new RastreabilidadeService(repo, proj);

        assertThrows(NotFoundException.class, () -> svc.delete(1));
    }
}
