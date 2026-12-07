package br.com.bw.backend.service;

import br.com.bw.backend.entity.Referencia;
import br.com.bw.backend.repository.ReferenciaRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfWriter;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;

class ReferenciaPdfExportServiceCoverageTest {

    @Test
    void exportsReferencesWithNullOptionalAndRequiredValues() {
        ReferenciaRepository repository = mock(ReferenciaRepository.class);
        when(repository.findAll(any(org.springframework.data.domain.Sort.class)))
                .thenReturn(List.of(Referencia.builder().build(),
                        Referencia.builder().precoReferencia(new BigDecimal("8.5")).build()));

        byte[] pdf = new ReferenciaPdfExportService(repository).exportPdf();

        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
        assertEquals("%PDF", new String(pdf, 0, 4, java.nio.charset.StandardCharsets.US_ASCII));
    }

    @Test
    void propagatesRepositoryFailure() {
        ReferenciaRepository repository = mock(ReferenciaRepository.class);
        when(repository.findAll(any(org.springframework.data.domain.Sort.class)))
                .thenThrow(new IllegalStateException("database unavailable"));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> new ReferenciaPdfExportService(repository).exportPdf());

        assertEquals("database unavailable", error.getMessage());
    }

    @Test
    void wrapsDocumentWriteFailureAsAnIllegalStateException() {
        ReferenciaRepository repository = mock(ReferenciaRepository.class);
        when(repository.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of());

        try (var writer = mockStatic(PdfWriter.class);
             var construction = mockConstruction(Document.class, (document, context) ->
                     doThrow(new DocumentException("write failed")).when(document).add(any(Element.class)))) {
            writer.when(() -> PdfWriter.getInstance(any(Document.class), any(OutputStream.class)))
                    .thenReturn(mock(PdfWriter.class));

            IllegalStateException error = assertThrows(IllegalStateException.class,
                    () -> new ReferenciaPdfExportService(repository).exportPdf());

            assertEquals("Erro ao gerar PDF da tabela de preços referência", error.getMessage());
            assertInstanceOf(DocumentException.class, error.getCause());
        }
    }
}
