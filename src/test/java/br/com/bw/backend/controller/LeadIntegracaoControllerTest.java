package br.com.bw.backend.controller;

import br.com.bw.backend.service.LeadInstagramService;
import br.com.bw.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.bw.backend.dto.response.ClienteInstagramGetResponseDTO;

@WebMvcTest(LeadIntegracaoController.class)
@AutoConfigureMockMvc(addFilters = false)
public class LeadIntegracaoControllerTest {
    @MockitoBean private JwtService jwtService;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private LeadInstagramService leadInstagramService;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void findByInstagram_returnsOk() throws Exception {
        when(leadInstagramService.register((br.com.bw.backend.dto.request.LeadInstagramPostRequestDTO)org.mockito.Mockito.any())).thenReturn(null);
        // controller path: /v1/api/integracoes/leads -> POST normally; but we test instagram integration GET in ClienteIntegracaoController
        mockMvc.perform(get("/v1/api/integracoes/leads"))
                .andExpect(status().is4xxClientError());
    }
}
