package br.com.bw.backend.controller;

import br.com.bw.backend.service.MinhaContaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.when;

import br.com.bw.backend.dto.response.MinhaContaGetResponseDTO;

@WebMvcTest(MinhaContaController.class)
@AutoConfigureMockMvc(addFilters = false)
public class MinhaContaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private MinhaContaService minhaContaService;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void getAccount_returnsOk() throws Exception {
        when(minhaContaService.find()).thenReturn(new MinhaContaGetResponseDTO(null, null));
        mockMvc.perform(get("/v1/minha-conta"))
                .andExpect(status().isOk());
    }
}
