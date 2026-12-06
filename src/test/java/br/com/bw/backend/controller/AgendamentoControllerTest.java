package br.com.bw.backend.controller;

import br.com.bw.backend.service.AgendamentoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(AgendamentoController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AgendamentoControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private AgendamentoService agendamentoService;

    @Test void contextLoads() { assertNotNull(mockMvc); }

    @Test
    void postRequest_returnsBadRequest_when_empty() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/v1/agendamentos")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest());
    }
}
