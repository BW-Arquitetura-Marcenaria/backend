package br.com.bw.backend.service;

import br.com.bw.backend.config.ClicksignProperties;
import br.com.bw.backend.dto.request.AssinaturaSignatarioPostRequestDTO;
import br.com.bw.backend.entity.Projeto;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.repository.AssinaturaContratoRepository;
import br.com.bw.backend.repository.AssinaturaSignatarioRepository;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AssinaturaContratoValidationTest {
    private final AssinaturaContratoRepository contracts = mock(AssinaturaContratoRepository.class);
    private final ProjetoService projects = mock(ProjetoService.class);
    private final ClicksignClient client = mock(ClicksignClient.class);
    private final ClicksignProperties properties = new ClicksignProperties();
    private final AssinaturaContratoService service = new AssinaturaContratoService(
            contracts, mock(AssinaturaSignatarioRepository.class), projects, client,
            Validation.buildDefaultValidatorFactory().getValidator(), properties);
    private final MockMultipartFile file = new MockMultipartFile("arquivo", "contrato.pdf",
            "application/pdf", new byte[]{1});

    @Test
    void normalizesValidSignerBeforeSending() {
        Projeto project = new Projeto();
        project.setTituloProjeto("Projeto");
        when(projects.findById(1)).thenReturn(project);
        when(client.createEnvelope(anyString())).thenReturn("envelope");
        when(client.addDocument(anyString(), anyString(), anyString())).thenReturn("document");
        when(client.addSigner(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn("signer");
        when(contracts.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.sendForSignature(1, file, List.of(
                new AssinaturaSignatarioPostRequestDTO(" Nome Exemplo ", "nome@example.com",
                        "52998224725", "(11) 98765-4321")));

        verify(client).addSigner("envelope", "Nome Exemplo", "nome@example.com",
                "11987654321", "529.982.247-25");
        assertEquals("529.982.247-25", result.getSignatarios().get(0).getCpf());
    }

    @Test
    void rejectsInvalidSignersBeforeCreatingEnvelope() {
        var valid = new AssinaturaSignatarioPostRequestDTO("Nome Exemplo", "nome@example.com",
                "529.982.247-25", "11987654321");
        for (var invalid : Arrays.asList(
                new AssinaturaSignatarioPostRequestDTO("Nome", "nome@example.com", "52998224724", null),
                new AssinaturaSignatarioPostRequestDTO("Nome", "nome@example.com", "11111111111", null),
                new AssinaturaSignatarioPostRequestDTO("Nome", "nome@example.com", "529x98224725", null),
                new AssinaturaSignatarioPostRequestDTO("Nome", "nome@example.com", null, "+5511987654321"),
                new AssinaturaSignatarioPostRequestDTO("Nome", "nome@example.com", null, "1198765432x"),
                new AssinaturaSignatarioPostRequestDTO("Nome", "not-an-email", null, null))) {
            assertThrows(BusinessValidationException.class, () -> service.sendForSignature(1, file, List.of(valid, invalid)));
        }
        assertThrows(BusinessValidationException.class,
                () -> service.sendForSignature(1, file, Arrays.asList(valid, null)));
        verifyNoInteractions(projects, client);
    }

    @Test
    void requiresPhoneForSmsAndWhatsapp() {
        var signer = new AssinaturaSignatarioPostRequestDTO("Nome Exemplo", "nome@example.com", null, null);
        for (String method : List.of("sms", "whatsapp")) {
            properties.setAuthMethod(method);
            assertThrows(BusinessValidationException.class, () -> service.sendForSignature(1, file, List.of(signer)));
        }
        verifyNoInteractions(projects, client);
    }

    @Test
    void rejectsFilesOverClicksignLimitBeforeCreatingEnvelope() {
        MultipartFile oversized = mock(MultipartFile.class);
        when(oversized.isEmpty()).thenReturn(false);
        when(oversized.getSize()).thenReturn(10L * 1024 * 1024 + 1);
        assertThrows(BusinessValidationException.class, () -> service.sendForSignature(1, oversized, List.of()));
        verifyNoInteractions(projects, client);
    }
}
