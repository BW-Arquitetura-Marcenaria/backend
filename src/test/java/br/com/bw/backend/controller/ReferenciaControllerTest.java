package br.com.bw.backend.controller;

import br.com.bw.backend.service.ReferenciaService;
import br.com.bw.backend.service.ReferenciaPdfExportService;
import br.com.bw.backend.service.ReferenciaExcelExportService;
import br.com.bw.backend.mapper.ReferenciaMapper;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@WebMvcTest(ReferenciaController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ReferenciaControllerTest {
    @MockitoBean private JwtService jwtService;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private ReferenciaService referenciaService;
    @MockitoBean private ReferenciaPdfExportService referenciaPdfExportService;
    @MockitoBean private ReferenciaExcelExportService referenciaExcelExportService;
    @MockitoBean private ReferenciaMapper referenciaMapper;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void listAll_returnsOk() throws Exception {
        when(referenciaService.listAll((Pageable)org.mockito.Mockito.any())).thenReturn(Page.empty());
        mockMvc.perform(get("/v1/referencias"))
                .andExpect(status().isOk());
    }
}
