package br.com.bw.backend.controller;

import br.com.bw.backend.service.ConviteAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(ConviteAdminController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ConviteAdminControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private ConviteAdminService conviteAdminService;

    @Test void contextLoads() { assertNotNull(mockMvc); }

    @Test
    void validar_returnsBadRequest_when_no_token() throws Exception {
        mockMvc.perform(get("/v1/api/convite-admin/validar"))
                .andExpect(status().isBadRequest());
    }
}
