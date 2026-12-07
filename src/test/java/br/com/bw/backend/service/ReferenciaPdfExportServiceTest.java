package br.com.bw.backend.service;

import br.com.bw.backend.entity.Referencia;
import br.com.bw.backend.entity.enums.CategoriaReferencia;
import br.com.bw.backend.entity.enums.UnidadeReferencia;
import br.com.bw.backend.repository.ReferenciaRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReferenciaPdfExportServiceTest {

    @Test
    void exportPdf_empty_and_nonempty() {
        ReferenciaRepository repo = mock(ReferenciaRepository.class);
        when(repo.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of());

        ReferenciaPdfExportService svc = new ReferenciaPdfExportService(repo);
        byte[] emptyPdf = svc.exportPdf();
        assertNotNull(emptyPdf);
        assertTrue(emptyPdf.length > 0);

        Referencia r = new Referencia();
        r.setCategoria(CategoriaReferencia.MARCENARIA_PLANEJADA);
        r.setPrecoReferencia(new BigDecimal("12.34"));
        r.setDescricao("desc");
        r.setMaterialBase("mat");
        r.setUnidade(UnidadeReferencia.UNIDADE);
        r.setDataAtualizacao(LocalDateTime.now());

        when(repo.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of(r));
        byte[] pdf = svc.exportPdf();
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }
}
