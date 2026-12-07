package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.AssinaturaSignatarioPostRequestDTO;
import br.com.bw.backend.config.ClicksignProperties;
import br.com.bw.backend.entity.AssinaturaContrato;
import br.com.bw.backend.entity.AssinaturaSignatario;
import br.com.bw.backend.entity.Projeto;
import br.com.bw.backend.entity.enums.StatusAssinatura;
import br.com.bw.backend.entity.enums.StatusSignatario;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.exception.ClicksignIntegrationException;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.repository.AssinaturaContratoRepository;
import br.com.bw.backend.repository.AssinaturaSignatarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssinaturaContratoService {

    private static final long LIMITE_ARQUIVO_BYTES = 10L * 1024 * 1024;

    private final AssinaturaContratoRepository assinaturaContratoRepository;
    private final AssinaturaSignatarioRepository assinaturaSignatarioRepository;
    private final ProjetoService projetoService;
    private final ClicksignClient clicksignClient;
    private final Validator validator;
    private final ClicksignProperties clicksignProperties;

    @Transactional
    public AssinaturaContrato sendForSignature(
            Integer projetoId, MultipartFile arquivo, List<AssinaturaSignatarioPostRequestDTO> signatarios) {

        if (arquivo == null || arquivo.isEmpty()) {
            throw new BusinessValidationException("O arquivo do contrato é obrigatório.");
        }
        if (arquivo.getSize() > LIMITE_ARQUIVO_BYTES) {
            throw new BusinessValidationException("O contrato deve ter no máximo 10 MB.");
        }
        if (signatarios == null || signatarios.isEmpty()) {
            throw new BusinessValidationException("É necessário informar ao menos um signatário.");
        }

        List<AssinaturaSignatarioPostRequestDTO> signatariosValidados = signatarios.stream()
                .map(this::validarSignatario)
                .toList();

        Projeto projeto = projetoService.findById(projetoId);

        String nomeArquivo = arquivo.getOriginalFilename() != null
                ? arquivo.getOriginalFilename()
                : "contrato-" + projetoId + ".pdf";

        String conteudoBase64 = encodeToBase64(arquivo, nomeArquivo);

        log.info("Enviando contrato do projeto {} para assinatura na Clicksign", projetoId);

        String envelopeId = clicksignClient.createEnvelope(
                "Contrato - " + projeto.getTituloProjeto() + " (#" + projetoId + ")");
        String documentId = clicksignClient.addDocument(envelopeId, nomeArquivo, conteudoBase64);

        AssinaturaContrato assinatura = AssinaturaContrato.builder()
                .projeto(projeto)
                .envelopeId(envelopeId)
                .documentId(documentId)
                .nomeArquivo(nomeArquivo)
                .status(StatusAssinatura.RASCUNHO)
                .build();

        for (AssinaturaSignatarioPostRequestDTO signatarioDTO : signatariosValidados) {
            String signerId = clicksignClient.addSigner(
                    envelopeId,
                    signatarioDTO.nome(),
                    signatarioDTO.email(),
                    signatarioDTO.telefone(),
                    signatarioDTO.cpf());

            clicksignClient.addQualificationRequirement(envelopeId, documentId, signerId);
            clicksignClient.addAuthenticationRequirement(envelopeId, documentId, signerId);

            assinatura.getSignatarios().add(AssinaturaSignatario.builder()
                    .assinatura(assinatura)
                    .signerId(signerId)
                    .nome(signatarioDTO.nome())
                    .email(signatarioDTO.email())
                    .cpf(signatarioDTO.cpf())
                    .status(StatusSignatario.PENDENTE)
                    .build());
        }

        AssinaturaContrato salva = assinaturaContratoRepository.save(assinatura);

        clicksignClient.activateEnvelope(envelopeId);
        clicksignClient.notifyEnvelope(envelopeId);

        salva.setStatus(StatusAssinatura.ENVIADO);

        log.info(
                "Contrato do projeto {} enviado para assinatura - envelopeId: {}",
                projetoId,
                envelopeId
        );

        return salva;
    }

    private AssinaturaSignatarioPostRequestDTO validarSignatario(AssinaturaSignatarioPostRequestDTO signatario) {
        if (signatario == null) {
            throw new BusinessValidationException("Os dados do signatário são obrigatórios.");
        }
        var violacoes = validator.validate(signatario);
        if (!violacoes.isEmpty()) {
            throw new BusinessValidationException(violacoes.iterator().next().getMessage());
        }
        String cpf = signatario.cpf();
        if (cpf != null) {
            String digitos = cpf.replaceAll("[.\\-]", "");
            cpf = digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "."
                    + digitos.substring(6, 9) + "-" + digitos.substring(9);
        }
        String telefone = signatario.telefone() == null ? null
                : signatario.telefone().replaceAll("[() -]", "");
        String auth = clicksignProperties.getAuthMethod();
        if (("sms".equalsIgnoreCase(auth) || "whatsapp".equalsIgnoreCase(auth)) && telefone == null) {
            throw new BusinessValidationException("Telefone do signatário é obrigatório para autenticação por SMS ou WhatsApp.");
        }
        return new AssinaturaSignatarioPostRequestDTO(signatario.nome().trim(), signatario.email().trim(), cpf, telefone);
    }

    public List<AssinaturaContrato> listByProjectId(Integer projetoId) {
        projetoService.findById(projetoId);
        return assinaturaContratoRepository.findByProjetoId(projetoId);
    }

    public AssinaturaContrato findByProjectAndId(Integer projetoId, Integer id) {
        projetoService.findById(projetoId);
        return assinaturaContratoRepository.findByIdAndProjetoId(id, projetoId)
                .orElseThrow(() -> new NotFoundException("Assinatura não encontrada"));
    }

    @Transactional
    public void processWebhookEvent(String documentId, String eventoClicksign, String signerId) {
        if (documentId == null || documentId.isBlank()) {
            log.warn("Webhook da Clicksign recebido sem document.key - evento: {}", eventoClicksign);
            return;
        }

        AssinaturaContrato assinatura = assinaturaContratoRepository.findByDocumentId(documentId).orElse(null);
        if (assinatura == null) {
            log.warn("Webhook da Clicksign recebido para documento desconhecido: {}", documentId);
            return;
        }

        String evento = eventoClicksign == null ? "" : eventoClicksign.toLowerCase(Locale.ROOT);

        if ("sign".equals(evento) && signerId != null && !signerId.isBlank()) {
            assinaturaSignatarioRepository
                    .findBySignerIdAndAssinatura(signerId, assinatura)
                    .ifPresentOrElse(
                            signatario -> signatario.setStatus(StatusSignatario.ASSINADO),
                            () -> log.warn(
                                    "Signatário {} não encontrado na assinatura {}",
                                    signerId, assinatura.getId()
                            )
                    );
        }

        switch (evento) {
            case "auto_close", "document_closed", "close" -> assinatura.setStatus(StatusAssinatura.CONCLUIDO);
            case "cancel", "deadline", "envelope_canceled" -> assinatura.setStatus(StatusAssinatura.CANCELADO);
            case "refusal", "sign_refused" -> assinatura.setStatus(StatusAssinatura.RECUSADO);
            default -> log.info("Evento da Clicksign não mapeado para alteração de status: {}", eventoClicksign);
        }

        assinaturaContratoRepository.save(assinatura);
    }

    private String encodeToBase64(MultipartFile arquivo, String nomeArquivo) {
        String mimeType = arquivo.getContentType() != null ? arquivo.getContentType() : "application/pdf";
        try {
            String base64 = Base64.getEncoder().encodeToString(arquivo.getBytes());
            return "data:" + mimeType + ";base64," + base64;
        } catch (IOException e) {
            throw new ClicksignIntegrationException("Falha ao ler o arquivo " + nomeArquivo, e);
        }
    }
}
