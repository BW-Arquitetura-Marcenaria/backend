package br.com.bw.backend.controller;

import br.com.bw.backend.config.ClicksignProperties;
import br.com.bw.backend.service.AssinaturaContratoService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClicksignWebhookControllerMissedCoverageTest {

    @Test
    void rejectsMissingBlankAndWrongSecretsAndSignatures() {
        AssinaturaContratoService service = mock(AssinaturaContratoService.class);
        ObjectMapper mapper = new ObjectMapper();
        MockHttpServletRequest request = new MockHttpServletRequest();

        ClicksignProperties noSecret = new ClicksignProperties();
        noSecret.setWebhookSecret(" ");
        ClicksignWebhookController noSecretController =
                new ClicksignWebhookController(service, noSecret, mapper);
        assertEquals(401, noSecretController.receive("{}".getBytes(StandardCharsets.UTF_8), "abc", request).getStatusCode().value());

        noSecret.setWebhookSecret("secret");
        assertEquals(401, noSecretController.receive("{}".getBytes(StandardCharsets.UTF_8), null, request).getStatusCode().value());
        assertEquals(401, noSecretController.receive("{}".getBytes(StandardCharsets.UTF_8), " ", request).getStatusCode().value());
        assertEquals(401, noSecretController.receive("{}".getBytes(StandardCharsets.UTF_8), "sha256=wrong", request).getStatusCode().value());
    }

    @Test
    void acceptsHexBase64AndPrefixedHexSignaturesAndProcessesPayload() throws Exception {
        AssinaturaContratoService service = mock(AssinaturaContratoService.class);
        ClicksignProperties properties = new ClicksignProperties();
        properties.setWebhookSecret("top-secret");
        ObjectMapper mapper = new ObjectMapper();
        ClicksignWebhookController controller =
                new ClicksignWebhookController(service, properties, mapper);
        MockHttpServletRequest request = new MockHttpServletRequest();
        byte[] body = ("{\"event\":{\"name\":\"sign\",\"data\":{\"signer\":{\"key\":\"signer-9\"}}},"
                + "\"document\":{\"key\":\"document-7\"}}").getBytes(StandardCharsets.UTF_8);

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("top-secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hmac = mac.doFinal(body);
        String hex = HexFormat.of().formatHex(hmac);
        String base64 = Base64.getEncoder().encodeToString(hmac);

        assertEquals(200, controller.receive(body, hex, request).getStatusCode().value());
        assertEquals(200, controller.receive(body, "sha256=" + hex, request).getStatusCode().value());
        assertEquals(200, controller.receive(body, base64, request).getStatusCode().value());

        verify(service, org.mockito.Mockito.times(3))
                .processWebhookEvent("document-7", "sign", "signer-9");
    }

    @Test
    void returnsUnprocessableEntityForMalformedPayloadOrServiceFailure() {
        AssinaturaContratoService service = mock(AssinaturaContratoService.class);
        ClicksignProperties properties = new ClicksignProperties();
        properties.setWebhookSecret("secret");
        ObjectMapper mapper = new ObjectMapper();
        ClicksignWebhookController controller =
                new ClicksignWebhookController(service, properties, mapper);
        MockHttpServletRequest request = new MockHttpServletRequest();

        byte[] body = "{bad json".getBytes(StandardCharsets.UTF_8);
        Mac mac;
        try {
            mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec("secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        String signature = HexFormat.of().formatHex(mac.doFinal(body));
        assertEquals(422, controller.receive(body, signature, request).getStatusCode().value());

        byte[] validBody = "{\"event\":{\"name\":\"cancel\"},\"document\":{\"key\":\"d\"}}"
                .getBytes(StandardCharsets.UTF_8);
        try {
            mac.reset();
            mac.init(new SecretKeySpec("secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        String validSignature = HexFormat.of().formatHex(mac.doFinal(validBody));
        doThrow(new IllegalStateException("processing failed"))
                .when(service).processWebhookEvent("d", "cancel", null);
        assertEquals(422, controller.receive(validBody, validSignature, request).getStatusCode().value());
    }
}
