package br.com.bw.backend.controller;

import br.com.bw.backend.service.ClienteConviteService;
import br.com.bw.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(ClienteConviteController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ClienteConviteControllerTest {
    @MockitoBean private JwtService jwtService;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ClienteConviteService clienteConviteService;

    @Test void contextLoads() { assertNotNull(mockMvc); }

    @Test
    void postInvite_returnsCreated_when_valid() throws Exception {
        // since service is mocked, posting minimal JSON should not fail mapping
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/v1/admin/funil/convites")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{\"nomeCompleto\":\"A B\",\"email\":\"a@b.com\"}"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isCreated());
    }
}
