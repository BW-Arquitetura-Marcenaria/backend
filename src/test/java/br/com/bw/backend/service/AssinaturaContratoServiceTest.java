package br.com.bw.backend.service;

import br.com.bw.backend.entity.AssinaturaContrato;
import br.com.bw.backend.entity.AssinaturaSignatario;
import br.com.bw.backend.entity.Projeto;
import br.com.bw.backend.entity.enums.StatusAssinatura;
import br.com.bw.backend.entity.enums.StatusSignatario;
import br.com.bw.backend.config.ClicksignProperties;
import jakarta.validation.Validation;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.exception.ClicksignIntegrationException;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.repository.AssinaturaContratoRepository;
import br.com.bw.backend.repository.AssinaturaSignatarioRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AssinaturaContratoServiceTest {

    @Test
    void sendForSignature_validations() {
        var repo = mock(AssinaturaContratoRepository.class);
        var signRepo = mock(AssinaturaSignatarioRepository.class);
        var projetoService = mock(ProjetoService.class);
        var click = mock(ClicksignClient.class);

        AssinaturaContratoService svc = new AssinaturaContratoService(repo, signRepo, projetoService, click,
                Validation.buildDefaultValidatorFactory().getValidator(), new ClicksignProperties());

        // null file
        assertThrows(BusinessValidationException.class, () -> svc.sendForSignature(1, null, List.of()));

        // empty signatarios
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        assertThrows(BusinessValidationException.class, () -> svc.sendForSignature(1, file, List.of()));
    }

    @Test
    void processWebhookEvent_updates_status_and_signatario() {
        var repo = mock(AssinaturaContratoRepository.class);
        var signRepo = mock(AssinaturaSignatarioRepository.class);
        var projetoService = mock(ProjetoService.class);
        var click = mock(ClicksignClient.class);

        AssinaturaContratoService svc = new AssinaturaContratoService(repo, signRepo, projetoService, click,
                Validation.buildDefaultValidatorFactory().getValidator(), new ClicksignProperties());

        AssinaturaContrato a = new AssinaturaContrato();
        a.setId(10);
        a.setDocumentId("doc-1");
        a.setStatus(StatusAssinatura.RASCUNHO);

        when(repo.findByDocumentId("doc-1")).thenReturn(Optional.of(a));

        AssinaturaSignatario s = new AssinaturaSignatario();
        s.setAssinatura(a);
        s.setStatus(StatusSignatario.PENDENTE);

        when(signRepo.findBySignerIdAndAssinatura("signer-1", a)).thenReturn(Optional.of(s));

        svc.processWebhookEvent("doc-1", "sign", "signer-1");
        assertEquals(StatusSignatario.ASSINADO, s.getStatus());

        svc.processWebhookEvent("doc-1", "document_closed", null);
        assertEquals(StatusAssinatura.CONCLUIDO, a.getStatus());

        svc.processWebhookEvent(null, "any", null); // should just return
        verify(repo, atLeastOnce()).save(a);
    }
}
