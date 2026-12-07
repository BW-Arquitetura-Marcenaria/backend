package br.com.bw.backend.controller;

import br.com.bw.backend.service.ConviteAdminService;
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

@WebMvcTest(ConviteAdminController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ConviteAdminControllerTest {
    @MockitoBean private JwtService jwtService;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ConviteAdminService conviteAdminService;

    @Test void contextLoads() { assertNotNull(mockMvc); }

    @Test
    void validar_returnsBadRequest_when_no_token() throws Exception {
        mockMvc.perform(get("/v1/api/convite-admin/validar"))
                .andExpect(status().isBadRequest());
    }
}
