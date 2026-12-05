package br.com.bw.backend.service;

import br.com.bw.backend.repository.FinanceiroRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FinanceiroExcelImportServiceMinimalTest {

    @Test
    void importExcel_throws_on_null_file() {
        FinanceiroRepository repo = mock(FinanceiroRepository.class);
        FinanceiroExcelImportService svc = new FinanceiroExcelImportService(repo);
        assertThrows(RuntimeException.class, () -> svc.importExcel(null));
    }
}
