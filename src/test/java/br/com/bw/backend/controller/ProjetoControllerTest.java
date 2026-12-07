package br.com.bw.backend.controller;

import br.com.bw.backend.service.ProjetoService;
import br.com.bw.backend.security.JwtService;
import br.com.bw.backend.mapper.ProjetoMapper;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@WebMvcTest(ProjetoController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ProjetoControllerTest {
    @MockitoBean private ProjetoMapper projetoMapper;
    @MockitoBean private JwtService jwtService;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private ProjetoService projetoService;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void listAll_returnsOk() throws Exception {
        when(projetoService.findAll((Pageable)org.mockito.Mockito.any())).thenReturn(Page.empty());
        mockMvc.perform(get("/v1/projetos"))
                .andExpect(status().isOk());
    }
}
