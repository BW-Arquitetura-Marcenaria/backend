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

class ReferenciaExcelExportServiceTest {

    @Test
    void exportExcel_empty_and_nonempty() {
        ReferenciaRepository repo = mock(ReferenciaRepository.class);
        when(repo.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of());

        ReferenciaExcelExportService svc = new ReferenciaExcelExportService(repo);
        byte[] empty = svc.exportExcel();
        assertNotNull(empty);
        assertTrue(empty.length > 0);

        Referencia r = new Referencia();
        r.setCategoria(CategoriaReferencia.MARCENARIA_PLANEJADA);
        r.setPrecoReferencia(new BigDecimal("5.50"));
        r.setDescricao("d");
        r.setMaterialBase("m");
        r.setUnidade(UnidadeReferencia.UNIDADE);
        r.setDataAtualizacao(LocalDateTime.now());

        when(repo.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of(r));
        byte[] out = svc.exportExcel();
        assertNotNull(out);
        assertTrue(out.length > 0);
    }
}
