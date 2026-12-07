package br.com.bw.backend.service;

import br.com.bw.backend.entity.Referencia;
import br.com.bw.backend.repository.ReferenciaRepository;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.*;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReferenciaExcelExportServiceCoverageTest {

    @Test
    void exportsNullableAndPresentReferenceValues() throws Exception {
        ReferenciaRepository repository = mock(ReferenciaRepository.class);
        when(repository.findAll(any(org.springframework.data.domain.Sort.class)))
                .thenReturn(List.of(Referencia.builder().build(),
                        Referencia.builder().precoReferencia(new BigDecimal("8.50")).build()));

        byte[] export = new ReferenciaExcelExportService(repository).exportExcel();

        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(export))) {
            var sheet = workbook.getSheet("Tabela de Preços Referência");
            var sparseRow = sheet.getRow(4);
            assertEquals("-", sparseRow.getCell(0).getStringCellValue());
            assertEquals("-", sparseRow.getCell(1).getStringCellValue());
            assertEquals("-", sparseRow.getCell(2).getStringCellValue());
            assertEquals("-", sparseRow.getCell(3).getStringCellValue());
            assertEquals("-", sparseRow.getCell(4).getStringCellValue());
            assertEquals("-", sparseRow.getCell(5).getStringCellValue());

            var pricedRow = sheet.getRow(5);
            assertEquals(8.50, pricedRow.getCell(1).getNumericCellValue());
        }
    }

    @Test
    void propagatesRepositoryFailure() {
        ReferenciaRepository repository = mock(ReferenciaRepository.class);
        when(repository.findAll(any(org.springframework.data.domain.Sort.class)))
                .thenThrow(new IllegalStateException("database unavailable"));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> new ReferenciaExcelExportService(repository).exportExcel());

        assertEquals("database unavailable", error.getMessage());
    }

    @Test
    void wrapsWorkbookWriteFailureAsAnIllegalStateException() {
        ReferenciaRepository repository = mock(ReferenciaRepository.class);
        when(repository.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of());

        try (var construction = mockConstruction(XSSFWorkbook.class, (workbook, context) -> {
            XSSFSheet sheet = mock(XSSFSheet.class);
            XSSFRow row = mock(XSSFRow.class);
            when(workbook.createSheet(anyString())).thenReturn(sheet);
            when(workbook.createFont()).thenReturn(mock(XSSFFont.class));
            when(workbook.createCellStyle()).thenReturn(mock(XSSFCellStyle.class));
            when(workbook.createDataFormat()).thenReturn(mock(XSSFDataFormat.class));
            when(sheet.createRow(anyInt())).thenReturn(row);
            when(row.createCell(anyInt())).thenReturn(mock(XSSFCell.class));
            doThrow(new IOException("write failed")).when(workbook).write(any(OutputStream.class));
        })) {
            IllegalStateException error = assertThrows(IllegalStateException.class,
                    () -> new ReferenciaExcelExportService(repository).exportExcel());

            assertEquals("Erro ao gerar Excel da tabela de preços referência", error.getMessage());
            assertInstanceOf(IOException.class, error.getCause());
        }
    }
}
