package br.com.bw.backend.controller;

import br.com.bw.backend.service.AssistenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(AssistenteController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AssistenteControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private AssistenteService assistenteService;

    @Test void contextLoads() { assertNotNull(mockMvc); }
}
