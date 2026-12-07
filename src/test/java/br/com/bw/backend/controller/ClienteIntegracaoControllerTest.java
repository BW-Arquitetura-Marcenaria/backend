package br.com.bw.backend.controller;

import br.com.bw.backend.service.ClienteIntegracaoService;
import br.com.bw.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(ClienteIntegracaoController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ClienteIntegracaoControllerTest {
    @MockitoBean private JwtService jwtService;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ClienteIntegracaoService clienteIntegracaoService;

    @Test void contextLoads() { assertNotNull(mockMvc); }
}
