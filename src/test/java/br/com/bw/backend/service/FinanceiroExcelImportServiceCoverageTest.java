package br.com.bw.backend.service;

import br.com.bw.backend.entity.Financeiro;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.repository.FinanceiroRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FinanceiroExcelImportServiceCoverageTest {

    @Test
    void missingQuantityCellIsReportedAsARowError() throws Exception {
        FinanceiroRepository repository = mock(FinanceiroRepository.class);
        var result = new FinanceiroExcelImportService(repository).importExcel(workbookWithRows(false));

        assertEquals(1, result.totalLinhasProcessadas());
        assertEquals(0, result.totalImportado());
        assertEquals(1, result.erros().size());
        assertTrue(result.erros().get(0).contains("Quantidade é obrigatória"));
        verify(repository, never()).save(any());
    }

    @Test
    void saveFailureIsIncludedInResultAndImportContinuesWithNextRow() throws Exception {
        FinanceiroRepository repository = mock(FinanceiroRepository.class);
        doThrow(new IllegalStateException("database unavailable")).when(repository).save(
                argThat(financeiro -> "Falha".equals(financeiro.getDescricao())));

        var result = new FinanceiroExcelImportService(repository).importExcel(workbookWithRows(true));

        assertEquals(2, result.totalLinhasProcessadas());
        assertEquals(1, result.totalImportado());
        assertEquals(1, result.erros().size());
        assertTrue(result.erros().get(0).contains("Linha 2: database unavailable"));
        verify(repository, times(2)).save(any(Financeiro.class));
    }

    private static MockMultipartFile workbookWithRows(boolean includeBothRows) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            var sheet = workbook.createSheet("Financeiro");
            sheet.createRow(0).createCell(0).setCellValue("Descrição");

            Row first = sheet.createRow(1);
            writeValidRequiredValues(first, "Falha");
            Row second = sheet.createRow(2);
            writeValidRequiredValues(second, "Continua");

            if (!includeBothRows) {
                first.removeCell(first.getCell(1));
                sheet.removeRow(second);
            }

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            workbook.write(output);
            return new MockMultipartFile("arquivo", "financeiro.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    output.toByteArray());
        }
    }

    private static void writeValidRequiredValues(Row row, String description) {
        row.createCell(0).setCellValue(description);
        row.createCell(1).setCellValue(2);
        row.createCell(2).setCellValue("10.00");
        row.createCell(3).setCellValue("1.00");
        row.createCell(4).setCellValue("21.00");
    }
}
