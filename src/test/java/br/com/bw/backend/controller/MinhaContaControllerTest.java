package br.com.bw.backend.controller;

import br.com.bw.backend.service.MinhaContaService;
import br.com.bw.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.when;

import br.com.bw.backend.dto.response.MinhaContaGetResponseDTO;

@WebMvcTest(MinhaContaController.class)
@AutoConfigureMockMvc(addFilters = false)
public class MinhaContaControllerTest {
    @MockitoBean private JwtService jwtService;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private MinhaContaService minhaContaService;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void getAccount_returnsOk() throws Exception {
        when(minhaContaService.find()).thenReturn(new MinhaContaGetResponseDTO(
                null, null, null, null, null, null, null, null, null, null));
        mockMvc.perform(get("/v1/minha-conta"))
                .andExpect(status().isOk());
    }
}
