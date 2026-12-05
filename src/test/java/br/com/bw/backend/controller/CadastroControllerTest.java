package br.com.bw.backend.controller;

import br.com.bw.backend.service.CadastroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(CadastroController.class)
@AutoConfigureMockMvc(addFilters = false)
public class CadastroControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private CadastroService cadastroService;

    @Test void contextLoads() { assertNotNull(mockMvc); }
}
