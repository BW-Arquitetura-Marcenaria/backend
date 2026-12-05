package br.com.bw.backend.service;

import br.com.bw.backend.entity.Referencia;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.repository.ReferenciaRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReferenciaServiceTest {

    @Test
    void listAll_delegates_to_repository() {
        ReferenciaRepository repo = mock(ReferenciaRepository.class);
        ReferenciaService svc = new ReferenciaService(repo);

        PageRequest p = PageRequest.of(0, 10);
        when(repo.findAll(p)).thenReturn(new PageImpl<>(List.of()));

        Page<Referencia> page = svc.listAll(p);
        assertNotNull(page);
        verify(repo).findAll(p);
    }

    @Test
    void save_sets_dataAtualizacao_and_returns_saved() {
        ReferenciaRepository repo = mock(ReferenciaRepository.class);
        ReferenciaService svc = new ReferenciaService(repo);

        Referencia r = new Referencia();
        r.setCategoria(br.com.bw.backend.entity.enums.CategoriaReferencia.MAO_DE_OBRA);

        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Referencia saved = svc.save(r);
        assertNotNull(saved.getDataAtualizacao());
        verify(repo).save(saved);
    }

    @Test
    void updateById_throws_when_not_found() {
        ReferenciaRepository repo = mock(ReferenciaRepository.class);
        ReferenciaService svc = new ReferenciaService(repo);

        when(repo.findById(1)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> svc.updateById(1, new Referencia()));
        assertEquals("Referência não encontrada", ex.getMessage());
    }

    @Test
    void deleteById_throws_when_not_found() {
        ReferenciaRepository repo = mock(ReferenciaRepository.class);
        ReferenciaService svc = new ReferenciaService(repo);

        when(repo.findById(2)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> svc.deleteById(2));
        assertEquals("Referência não encontrada", ex.getMessage());
    }
}
