package br.com.bw.backend.controller;

import br.com.bw.backend.service.AssinaturaContratoService;
import br.com.bw.backend.security.JwtService;
import br.com.bw.backend.config.ClicksignProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(ClicksignWebhookController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ClicksignWebhookControllerTest {
    @MockitoBean private ClicksignProperties clicksignProperties;
    @MockitoBean private JwtService jwtService;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private AssinaturaContratoService assinaturaContratoService;

    @Test void contextLoads() { assertNotNull(mockMvc); }

    @Test
    void postWebhook_returnsUnauthorized_when_signature_is_missing() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/v1/api/webhooks/clicksign")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isUnauthorized());
    }
}
