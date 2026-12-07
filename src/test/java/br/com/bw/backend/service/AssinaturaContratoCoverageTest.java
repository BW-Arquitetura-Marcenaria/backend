package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.AssinaturaSignatarioPostRequestDTO;
import br.com.bw.backend.config.ClicksignProperties;
import jakarta.validation.Validation;
import br.com.bw.backend.entity.*;
import br.com.bw.backend.entity.enums.*;
import br.com.bw.backend.exception.ClicksignIntegrationException;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AssinaturaContratoCoverageTest {
    private final AssinaturaContratoRepository contracts = mock(AssinaturaContratoRepository.class);
    private final AssinaturaSignatarioRepository signers = mock(AssinaturaSignatarioRepository.class);
    private final ProjetoService projects = mock(ProjetoService.class);
    private final ClicksignClient client = mock(ClicksignClient.class);
    private final AssinaturaContratoService service = new AssinaturaContratoService(contracts, signers, projects, client,
            Validation.buildDefaultValidatorFactory().getValidator(), new ClicksignProperties());
    private final AssinaturaSignatarioPostRequestDTO signer = new AssinaturaSignatarioPostRequestDTO(
            "Nome Exemplo", "mail@example.com", "52998224725", "11987654321");

    @Test
    void sendsAndFindsContracts() throws IOException {
        Projeto project = new Projeto();
        project.setTituloProjeto("Kitchen");
        when(projects.findById(3)).thenReturn(project);
        when(client.createEnvelope(anyString())).thenReturn("envelope");
        when(client.addDocument(anyString(), anyString(), anyString())).thenReturn("document");
        when(client.addSigner(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn("signer");
        when(contracts.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var result = service.sendForSignature(3, new MockMultipartFile("file", "contract.pdf", "application/pdf", new byte[]{1, 2}), List.of(signer));
        assertEquals(StatusAssinatura.ENVIADO, result.getStatus());
        assertEquals(1, result.getSignatarios().size());
        verify(client).addDocument("envelope", "contract.pdf", "data:application/pdf;base64,AQI=");
        verify(client).addQualificationRequirement("envelope", "document", "signer");
        verify(client).addAuthenticationRequirement("envelope", "document", "signer");
        verify(client).activateEnvelope("envelope");
        verify(client).notifyEnvelope("envelope");
        when(contracts.findByProjetoId(3)).thenReturn(List.of(result));
        assertEquals(List.of(result), service.listByProjectId(3));
        assertThrows(NotFoundException.class, () -> service.findByProjectAndId(3, 5));
        when(contracts.findByIdAndProjetoId(5, 3)).thenReturn(Optional.of(result));
        assertSame(result, service.findByProjectAndId(3, 5));
        MultipartFile broken = mock(MultipartFile.class);
        when(broken.getBytes()).thenThrow(new IOException("read"));
        assertThrows(ClicksignIntegrationException.class, () -> service.sendForSignature(3, broken, List.of(signer)));
    }

    @Test
    void handlesWebhookStatusesAndUnknownRecords() {
        AssinaturaContrato contract = new AssinaturaContrato();
        when(contracts.findByDocumentId("doc")).thenReturn(Optional.of(contract));
        service.processWebhookEvent("missing", "sign", "id");
        service.processWebhookEvent("doc", "sign", "missing");
        service.processWebhookEvent("doc", "cancel", null);
        assertEquals(StatusAssinatura.CANCELADO, contract.getStatus());
        service.processWebhookEvent("doc", "refusal", null);
        assertEquals(StatusAssinatura.RECUSADO, contract.getStatus());
        service.processWebhookEvent("doc", "close", null);
        assertEquals(StatusAssinatura.CONCLUIDO, contract.getStatus());
        service.processWebhookEvent("doc", null, null);
        verify(contracts, times(5)).save(contract);
    }
}
