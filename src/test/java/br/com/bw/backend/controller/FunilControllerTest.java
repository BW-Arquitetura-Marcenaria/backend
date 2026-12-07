package br.com.bw.backend.controller;

import br.com.bw.backend.service.FunilService;
import br.com.bw.backend.security.JwtService;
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

import java.util.List;


@WebMvcTest(FunilController.class)
@AutoConfigureMockMvc(addFilters = false)
public class FunilControllerTest {
    @MockitoBean private JwtService jwtService;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private FunilService funilService;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void findAll_returnsOk() throws Exception {
        when(funilService.findAll((String)org.mockito.Mockito.any())).thenReturn(new br.com.bw.backend.dto.response.FunilGetResponseDTO(0, java.math.BigDecimal.ZERO,0, List.of()));
        mockMvc.perform(get("/v1/admin/funil"))
                .andExpect(status().isOk());
    }
}
