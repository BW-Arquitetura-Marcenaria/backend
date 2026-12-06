package br.com.bw.backend.controller;

import br.com.bw.backend.service.RastreabilidadeService;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@WebMvcTest(RastreabilidadeController.class)
@AutoConfigureMockMvc(addFilters = false)
public class RastreabilidadeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private RastreabilidadeService rastreabilidadeService;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void listAll_returnsOk() throws Exception {
        when(rastreabilidadeService.findAll((Pageable)org.mockito.Mockito.any())).thenReturn(Page.empty());
        mockMvc.perform(get("/v1/rastreabilidades"))
                .andExpect(status().isOk());
    }
}
