package br.com.bw.backend.service;

import br.com.bw.backend.entity.Financeiro;
import br.com.bw.backend.repository.FinanceiroRepository;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.*;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FinanceiroExcelExportServiceCoverageTest {

    @Test
    void exportsPopulatedAndNullableFieldsAsExpected() throws Exception {
        FinanceiroRepository repository = mock(FinanceiroRepository.class);
        Financeiro populated = Financeiro.builder()
                .descricao("Mesa")
                .quantidade(3)
                .valor(new BigDecimal("25.50"))
                .frete(new BigDecimal("4.25"))
                .valorTotal(new BigDecimal("80.75"))
                .valorFinalDesconto(new BigDecimal("78.00"))
                .valorEntrada(new BigDecimal("20.00"))
                .receberEntrega(new BigDecimal("58.00"))
                .valorRecebidoFinal(new BigDecimal("78.00"))
                .valorTotalLiquido(new BigDecimal("74.00"))
                .dataPedido(LocalDate.of(2025, 1, 2))
                .dataEntrega(LocalDate.of(2025, 1, 10))
                .contatoCliente("cliente")
                .regiaoVenda("Sul")
                .build();
        Financeiro sparse = Financeiro.builder().build();
        when(repository.findAll(any(org.springframework.data.domain.Sort.class)))
                .thenReturn(List.of(populated, sparse));

        byte[] export = new FinanceiroExcelExportService(repository).exportExcel();

        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(export))) {
            var sheet = workbook.getSheet("Financeiro");
            var populatedRow = sheet.getRow(4);
            assertEquals("Mesa", populatedRow.getCell(0).getStringCellValue());
            assertEquals(3, populatedRow.getCell(1).getNumericCellValue());
            assertEquals(25.50, populatedRow.getCell(2).getNumericCellValue());
            assertEquals("02/01/2025", populatedRow.getCell(10).getStringCellValue());
            assertEquals("10/01/2025", populatedRow.getCell(11).getStringCellValue());
            assertEquals("cliente", populatedRow.getCell(12).getStringCellValue());
            assertEquals("Sul", populatedRow.getCell(13).getStringCellValue());

            var sparseRow = sheet.getRow(5);
            assertEquals("-", sparseRow.getCell(0).getStringCellValue());
            assertEquals("-", sparseRow.getCell(1).getStringCellValue());
            assertEquals("-", sparseRow.getCell(2).getStringCellValue());
            assertEquals("-", sparseRow.getCell(10).getStringCellValue());
        }
    }

    @Test
    void propagatesRepositoryFailureInsteadOfReturningAnExport() {
        FinanceiroRepository repository = mock(FinanceiroRepository.class);
        when(repository.findAll(any(org.springframework.data.domain.Sort.class)))
                .thenThrow(new IllegalStateException("database unavailable"));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> new FinanceiroExcelExportService(repository).exportExcel());

        assertEquals("database unavailable", error.getMessage());
    }

    @Test
    void wrapsWorkbookWriteFailureAsAnIllegalStateException() {
        FinanceiroRepository repository = mock(FinanceiroRepository.class);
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
                    () -> new FinanceiroExcelExportService(repository).exportExcel());

            assertEquals("Erro ao gerar Excel dos registros financeiros", error.getMessage());
            assertInstanceOf(IOException.class, error.getCause());
        }
    }
}
