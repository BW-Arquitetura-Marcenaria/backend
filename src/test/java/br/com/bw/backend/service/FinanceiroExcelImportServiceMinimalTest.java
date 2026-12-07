package br.com.bw.backend.service;

import br.com.bw.backend.entity.Financeiro;
import br.com.bw.backend.repository.FinanceiroRepository;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FinanceiroExcelImportServiceMinimalTest {

    @Test
    void importExcel_throws_on_null_file() {
        FinanceiroRepository repo = mock(FinanceiroRepository.class);
        FinanceiroExcelImportService svc = new FinanceiroExcelImportService(repo);
        assertThrows(RuntimeException.class, () -> svc.importExcel(null));
    }

    @Test
    void importsRowsSkipsBlanksAndReturnsRowErrors() throws Exception {
        FinanceiroRepository repo = mock(FinanceiroRepository.class);
        FinanceiroExcelImportService svc = new FinanceiroExcelImportService(repo);
        var result = svc.importExcel(workbookWithRows());

        assertEquals(9, result.totalLinhasProcessadas());
        assertEquals(2, result.totalImportado());
        assertEquals(7, result.erros().size());
        assertTrue(result.erros().get(0).contains("Quantidade é obrigatória"));
        assertTrue(result.erros().get(1).contains("Valor é obrigatório"));
        assertTrue(result.erros().get(2).contains("Frete é obrigatório"));
        assertTrue(result.erros().get(3).contains("Valor Total é obrigatório"));
        assertTrue(result.erros().get(4).contains("Quantidade inválida"));
        assertTrue(result.erros().get(5).contains("Valor monetário inválido"));
        assertTrue(result.erros().get(6).contains("Data inválida"));

        var saved = org.mockito.ArgumentCaptor.forClass(Financeiro.class);
        verify(repo, times(2)).save(saved.capture());
        assertEquals("Armário", saved.getAllValues().get(0).getDescricao());
        assertEquals(2, saved.getAllValues().get(0).getQuantidade());
        assertEquals("1250.50", saved.getAllValues().get(0).getValor().toPlainString());
        assertEquals("2515.00", saved.getAllValues().get(0).getValorTotal().toPlainString());
        assertEquals(LocalDate.of(2025, 1, 2), saved.getAllValues().get(0).getDataPedido());
        assertEquals(LocalDate.of(2025, 2, 3), saved.getAllValues().get(0).getDataEntrega());
        assertNull(saved.getAllValues().get(0).getValorEntrada());
        assertNull(saved.getAllValues().get(0).getContatoCliente());
        assertEquals("Sudeste", saved.getAllValues().get(0).getRegiaoVenda());
        assertNull(saved.getAllValues().get(1).getDataPedido());
        assertNull(saved.getAllValues().get(1).getDataEntrega());
    }

    @Test
    void reportsMissingHeaderAndUnreadableWorkbook() throws Exception {
        FinanceiroRepository repo = mock(FinanceiroRepository.class);
        FinanceiroExcelImportService svc = new FinanceiroExcelImportService(repo);
        assertThrows(RuntimeException.class,
                () -> svc.importExcel(excelFile(false)));

        MultipartFile unreadable = mock(MultipartFile.class);
        when(unreadable.isEmpty()).thenReturn(false);
        when(unreadable.getOriginalFilename()).thenReturn("broken.xlsx");
        when(unreadable.getInputStream()).thenThrow(new IOException("read failed"));
        assertThrows(RuntimeException.class, () -> svc.importExcel(unreadable));
        verify(repo, never()).save(any());
    }

    private static MockMultipartFile workbookWithRows() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            var sheet = workbook.createSheet("Financeiro");
            writeHeader(sheet.createRow(0), "Descrição");

            Row valid = sheet.createRow(1);
            valid.createCell(0).setCellValue("Armário");
            valid.createCell(1).setCellValue(2);
            valid.createCell(2).setCellValue("R$ 1.250,50");
            valid.createCell(3).setCellValue(15);
            valid.createCell(4).setCellValue("R$ 2.515,00");
            valid.createCell(5).setCellValue(2400);
            valid.createCell(6).setCellValue("-");
            valid.createCell(7).setCellValue("");
            valid.createCell(8).setCellValue(2000);
            valid.createCell(9).setCellValue(2415);
            CellStyle dateStyle = workbook.createCellStyle();
            CreationHelper helper = workbook.getCreationHelper();
            dateStyle.setDataFormat(helper.createDataFormat().getFormat("dd/MM/yyyy"));
            valid.createCell(10).setCellValue(LocalDateTime.of(2025, 1, 2, 0, 0));
            valid.getCell(10).setCellStyle(dateStyle);
            valid.createCell(11).setCellValue("03/02/2025");
            valid.createCell(12).setCellValue("-");
            valid.createCell(13).setCellValue("Sudeste");

            Row optionalDates = sheet.createRow(2);
            optionalDates.createCell(0).setCellValue("Sem datas");
            optionalDates.createCell(1).setCellValue(1);
            optionalDates.createCell(2).setCellValue("1");
            optionalDates.createCell(3).setCellValue("0");
            optionalDates.createCell(4).setCellValue("1");
            optionalDates.createCell(10).setCellValue("-");

            sheet.createRow(4);
            addInvalidRow(sheet.createRow(5), "-", "1", "1", "1", "01/01/2025");
            addInvalidRow(sheet.createRow(6), "2", "-", "1", "1", "01/01/2025");
            addInvalidRow(sheet.createRow(7), "2", "1", "-", "1", "01/01/2025");
            addInvalidRow(sheet.createRow(8), "2", "1", "1", "-", "01/01/2025");
            addInvalidRow(sheet.createRow(9), "abc", "1", "1", "1", "01/01/2025");
            addInvalidRow(sheet.createRow(10), "2", "bad", "1", "1", "01/01/2025");
            addInvalidRow(sheet.createRow(11), "2", "1", "1", "1", "31-12-2025");
            return toMultipartFile(workbook);
        }
    }

    private static MockMultipartFile excelFile(boolean validHeader) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Row header = workbook.createSheet("Financeiro").createRow(1);
            writeHeader(header, validHeader ? "Descrição" : "Outro cabeçalho");
            return toMultipartFile(workbook);
        }
    }

    private static void writeHeader(Row row, String firstCell) {
        row.createCell(0).setCellValue(firstCell);
    }

    private static void addInvalidRow(
            Row row, String quantity, String value, String freight, String total, String orderDate) {
        row.createCell(0).setCellValue("Linha inválida");
        row.createCell(1).setCellValue(quantity);
        row.createCell(2).setCellValue(value);
        row.createCell(3).setCellValue(freight);
        row.createCell(4).setCellValue(total);
        row.createCell(10).setCellValue(orderDate);
    }

    private static MockMultipartFile toMultipartFile(XSSFWorkbook workbook) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        workbook.write(output);
        return new MockMultipartFile("arquivo", "financeiro.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                output.toByteArray());
    }
}
