package br.com.bw.backend.controller;

import br.com.bw.backend.service.ReferenciaService;
import br.com.bw.backend.service.ReferenciaPdfExportService;
import br.com.bw.backend.service.ReferenciaExcelExportService;
import br.com.bw.backend.mapper.ReferenciaMapper;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@WebMvcTest(ReferenciaController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ReferenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private ReferenciaService referenciaService;
    @MockBean private ReferenciaPdfExportService referenciaPdfExportService;
    @MockBean private ReferenciaExcelExportService referenciaExcelExportService;
    @MockBean private ReferenciaMapper referenciaMapper;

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
