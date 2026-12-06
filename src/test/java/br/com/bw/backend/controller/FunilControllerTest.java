package br.com.bw.backend.controller;

import br.com.bw.backend.service.FunilService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;


@WebMvcTest(FunilController.class)
@AutoConfigureMockMvc(addFilters = false)
public class FunilControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private FunilService funilService;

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
