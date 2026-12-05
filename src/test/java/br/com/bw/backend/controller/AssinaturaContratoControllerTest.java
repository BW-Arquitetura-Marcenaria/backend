package br.com.bw.backend.controller;

import br.com.bw.backend.service.AssinaturaContratoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(AssinaturaContratoController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AssinaturaContratoControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private AssinaturaContratoService assinaturaContratoService;

    @Test void contextLoads() { assertNotNull(mockMvc); }
}
