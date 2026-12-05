package br.com.bw.backend.service;

import br.com.bw.backend.entity.Financeiro;
import br.com.bw.backend.repository.FinanceiroRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FinanceiroExcelExportServiceTest {

    @Test
    void exportExcel_empty_and_nonempty() {
        FinanceiroRepository repo = mock(FinanceiroRepository.class);
        when(repo.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of());

        FinanceiroExcelExportService svc = new FinanceiroExcelExportService(repo);
        byte[] empty = svc.exportExcel();
        assertNotNull(empty);

        Financeiro f = new Financeiro();
        f.setDescricao("d");
        when(repo.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of(f));

        byte[] out = svc.exportExcel();
        assertNotNull(out);
    }
}
