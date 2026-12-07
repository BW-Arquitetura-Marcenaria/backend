package br.com.bw.backend.controller;

import br.com.bw.backend.service.ContaAdminService;
import br.com.bw.backend.repository.EnderecoRepository;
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

@WebMvcTest(ContaAdminController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ContaAdminControllerTest {
    @MockitoBean private JwtService jwtService;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ContaAdminService contaAdminService;
    @MockitoBean private EnderecoRepository enderecoRepository;

    @Test void contextLoads() { assertNotNull(mockMvc); }

    @Test
    void getCompany_returnsOk() throws Exception {
        mockMvc.perform(get("/v1/admin/conta"))
                .andExpect(status().isOk());
    }
}
