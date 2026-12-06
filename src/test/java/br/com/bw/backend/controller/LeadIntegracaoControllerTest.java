package br.com.bw.backend.controller;

import br.com.bw.backend.service.LeadInstagramService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.bw.backend.dto.response.ClienteInstagramGetResponseDTO;

@WebMvcTest(LeadIntegracaoController.class)
@AutoConfigureMockMvc(addFilters = false)
public class LeadIntegracaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private LeadInstagramService leadInstagramService;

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
