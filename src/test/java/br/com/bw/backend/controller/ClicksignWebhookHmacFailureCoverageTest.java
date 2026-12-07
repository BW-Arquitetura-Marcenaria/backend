package br.com.bw.backend.controller;

import br.com.bw.backend.config.ClicksignProperties;
import br.com.bw.backend.service.AssinaturaContratoService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

class ClicksignWebhookHmacFailureCoverageTest {

    @Test
    void wrapsUnavailableHmacAlgorithm() {
        ClicksignProperties properties = new ClicksignProperties();
        properties.setWebhookSecret("configured-secret");
        ClicksignWebhookController controller = new ClicksignWebhookController(
                mock(AssinaturaContratoService.class), properties, new ObjectMapper());
        byte[] body = "{\"event\":{}}".getBytes(StandardCharsets.UTF_8);

        try (var mac = mockStatic(Mac.class)) {
            mac.when(() -> Mac.getInstance("HmacSHA256"))
                    .thenThrow(new NoSuchAlgorithmException("HmacSHA256 unavailable"));

            IllegalStateException failure = assertThrows(
                    IllegalStateException.class,
                    () -> controller.receive(body, "signature", new MockHttpServletRequest()));

            assertEquals("Falha ao calcular HMAC-SHA256 do webhook da Clicksign",
                    failure.getMessage());
            assertEquals(NoSuchAlgorithmException.class, failure.getCause().getClass());
        }
    }
}
