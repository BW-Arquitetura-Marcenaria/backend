package br.com.bw.backend.service;

import br.com.bw.backend.entity.Referencia;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.repository.ReferenciaRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReferenciaServiceCoverageTest {

    @Test
    void updatesAllEditableFieldsAndPersistsTheExistingRecord() {
        var repository = mock(ReferenciaRepository.class);
        var service = new ReferenciaService(repository);
        var current = new Referencia();
        current.setId(6);
        when(repository.findById(6)).thenReturn(Optional.of(current));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var changes = new Referencia();
        changes.setCategoria(br.com.bw.backend.entity.enums.CategoriaReferencia.MAO_DE_OBRA);
        changes.setPrecoReferencia(new BigDecimal("125.50"));
        changes.setDescricao("Instalação");
        changes.setMaterialBase("Madeira");
        changes.setUnidade(br.com.bw.backend.entity.enums.UnidadeReferencia.METRO_QUADRADO);

        assertSame(current, service.updateById(6, changes));
        assertEquals(changes.getCategoria(), current.getCategoria());
        assertEquals(changes.getPrecoReferencia(), current.getPrecoReferencia());
        assertEquals(changes.getDescricao(), current.getDescricao());
        assertEquals(changes.getMaterialBase(), current.getMaterialBase());
        assertEquals(changes.getUnidade(), current.getUnidade());
        assertNotNull(current.getDataAtualizacao());
        verify(repository).save(current);
    }

    @Test
    void deletesExistingReferenceAndRejectsMissingOne() {
        var repository = mock(ReferenciaRepository.class);
        var service = new ReferenciaService(repository);
        when(repository.findById(6)).thenReturn(Optional.of(new Referencia()));
        service.deleteById(6);
        verify(repository).deleteById(6);

        when(repository.findById(7)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.deleteById(7));
        verify(repository, never()).deleteById(7);
    }
}
