package br.com.bw.backend.service;

import br.com.bw.backend.entity.Projeto;
import br.com.bw.backend.entity.Rastreabilidade;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.repository.ProjetoRepository;
import br.com.bw.backend.repository.RastreabilidadeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RastreabilidadeServiceCoverageTest {

    @Test
    void listingDelegatesAndRequiresAnExistingProject() {
        var records = mock(RastreabilidadeRepository.class);
        var projects = mock(ProjetoRepository.class);
        var service = new RastreabilidadeService(records, projects);
        var pageable = PageRequest.of(0, 5);
        var page = new PageImpl<>(List.<Rastreabilidade>of());
        when(records.findAllComProjeto(pageable)).thenReturn(page);
        when(projects.findById(7)).thenReturn(Optional.of(Projeto.builder().id(7).build()));
        when(records.findByProjetoId(7, pageable)).thenReturn(page);

        assertSame(page, service.findAll(pageable));
        assertSame(page, service.listAllByProjeto(7, pageable));
        verify(records).findByProjetoId(7, pageable);
        assertThrows(NotFoundException.class, () -> service.listAllByProjeto(8, pageable));
    }

    @Test
    void saveAndUpdateValidateProjectAndPreservePersistedId() {
        var records = mock(RastreabilidadeRepository.class);
        var projects = mock(ProjetoRepository.class);
        var service = new RastreabilidadeService(records, projects);
        var project = Projeto.builder().id(7).build();
        var otherProject = Projeto.builder().id(7).tituloProjeto("Atualizado").build();
        when(projects.existsById(7)).thenReturn(true);
        when(projects.findById(7)).thenReturn(Optional.of(project));
        when(records.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var record = Rastreabilidade.builder().projeto(otherProject).build();

        assertTrue(service.validationRastreabilidadeSave(record) == false);
        assertSame(record, service.save(record));
        assertSame(project, record.getProjeto());

        var existing = Rastreabilidade.builder().id(12).build();
        when(records.findById(12)).thenReturn(Optional.of(existing));
        var replacement = Rastreabilidade.builder().id(99).projeto(otherProject).build();
        assertSame(replacement, service.update(12, replacement));
        assertEquals(12, replacement.getId());
        assertSame(project, replacement.getProjeto());

        when(records.findById(13)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.update(13, replacement));

        when(projects.existsById(20)).thenReturn(false);
        var invalid = Rastreabilidade.builder().projeto(Projeto.builder().id(20).build()).build();
        assertThrows(BusinessValidationException.class, () -> service.save(invalid));
        when(records.findById(14)).thenReturn(Optional.of(Rastreabilidade.builder().id(14).build()));
        assertThrows(BusinessValidationException.class, () -> service.update(14, invalid));
        assertTrue(service.validationRastreabilidadeSave(Rastreabilidade.builder().build()));
        assertTrue(service.validationRastreabilidadeSave(Rastreabilidade.builder()
                .projeto(Projeto.builder().build()).build()));
    }

    @Test
    void deleteRemovesOnlyExistingRecord() {
        var records = mock(RastreabilidadeRepository.class);
        var service = new RastreabilidadeService(records, mock(ProjetoRepository.class));
        when(records.existsById(4)).thenReturn(true);

        service.delete(4);

        verify(records).deleteById(4);
        when(records.existsById(5)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> service.delete(5));
    }
}
