package br.com.bw.backend.controller;

import br.com.bw.backend.config.ClicksignProperties;
import br.com.bw.backend.service.AssinaturaContratoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;

@RestController
@RequestMapping("/v1/api/webhooks/clicksign")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Webhook Clicksign", description = "Recebe notificações de eventos de assinatura da Clicksign")
public class ClicksignWebhookController {

    private static final String HEADER_HMAC = "Content-Hmac";

    private final AssinaturaContratoService assinaturaContratoService;
    private final ClicksignProperties properties;
    private final ObjectMapper objectMapper;

    @PostMapping
    @Operation(
            summary = "Receber evento de webhook da Clicksign",
            description = "Endpoint público chamado pela Clicksign a cada evento do envelope/documento "
                    + "(ex.: sign, auto_close, cancel, refusal). A autenticidade é validada pelo "
                    + "cabeçalho Content-Hmac (HMAC SHA-256 do corpo com o secret do webhook).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Evento processado"),
            @ApiResponse(responseCode = "401", description = "Assinatura HMAC ausente ou inválida")
    })
    public ResponseEntity<Void> receive(
            @RequestBody byte[] corpo,
            @RequestHeader(value = HEADER_HMAC, required = false) String assinaturaHmac,
            HttpServletRequest request) {

        log.info("Webhook Clicksign recebido");

        if (!isSignatureValid(corpo, assinaturaHmac)) {
            log.warn("Webhook da Clicksign com assinatura HMAC inválida recebido de {}", request.getRemoteAddr());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        log.info("Assinatura do webhook validada com sucesso");

        try {
            JsonNode raiz = objectMapper.readTree(corpo);
            String nomeEvento = raiz.path("event").path("name").asText(null);
            String documentId = raiz.path("document").path("key").asText(null);
            String signerId = raiz.path("event").path("data").path("signer").path("key").asText(null);

            log.info("Payload recebido da Clicksign: {}", corpo);

            assinaturaContratoService.processWebhookEvent(documentId, nomeEvento, signerId);
        } catch (Exception e) {
            log.error("Falha ao processar webhook da Clicksign", e);
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        }

        return ResponseEntity.ok().build();
    }

    private boolean isSignatureValid(byte[] corpo, String assinaturaRecebida) {
        String secret = properties.getWebhookSecret();

        if (secret == null || secret.isBlank()) {
            return false;
        }

        if (assinaturaRecebida == null || assinaturaRecebida.isBlank()) {
            return false;
        }

        byte[] hmac = computeHmac(corpo, secret);

        String recebida = assinaturaRecebida.trim();

        if (recebida.startsWith("sha256=")) {
            recebida = recebida.substring("sha256=".length());
        }

        String esperadaHex = HexFormat.of().formatHex(hmac);
        String esperadaBase64 = Base64.getEncoder().encodeToString(hmac);

        boolean bateHex = MessageDigest.isEqual(
                esperadaHex.getBytes(StandardCharsets.UTF_8),
                recebida.getBytes(StandardCharsets.UTF_8)
        );

        boolean bateBase64 = MessageDigest.isEqual(
                esperadaBase64.getBytes(StandardCharsets.UTF_8),
                recebida.getBytes(StandardCharsets.UTF_8)
        );

        return bateHex || bateBase64;
    }

    private byte[] computeHmac(byte[] corpo, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(corpo);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException(
                    "Falha ao calcular HMAC-SHA256 do webhook da Clicksign", e
            );
        }
    }
}
