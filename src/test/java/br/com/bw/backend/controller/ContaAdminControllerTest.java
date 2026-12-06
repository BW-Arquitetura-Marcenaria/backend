package br.com.bw.backend.controller;

import br.com.bw.backend.service.ContaAdminService;
import br.com.bw.backend.repository.EnderecoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(ContaAdminController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ContaAdminControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private ContaAdminService contaAdminService;
    @MockBean private EnderecoRepository enderecoRepository;

    @Test void contextLoads() { assertNotNull(mockMvc); }

    @Test
    void getCompany_returnsOk() throws Exception {
        mockMvc.perform(get("/v1/admin/conta"))
                .andExpect(status().isOk());
    }
}
