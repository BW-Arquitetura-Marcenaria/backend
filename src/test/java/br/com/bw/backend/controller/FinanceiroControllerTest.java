package br.com.bw.backend.controller;

import br.com.bw.backend.service.FinanceiroService;
import br.com.bw.backend.service.FinanceiroExcelExportService;
import br.com.bw.backend.service.FinanceiroExcelImportService;
import br.com.bw.backend.security.JwtService;
import br.com.bw.backend.mapper.FinanceiroMapper;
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

@WebMvcTest(FinanceiroController.class)
@AutoConfigureMockMvc(addFilters = false)
public class FinanceiroControllerTest {
    @MockitoBean private FinanceiroMapper financeiroMapper;
    @MockitoBean private JwtService jwtService;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private FinanceiroService financeiroService;
    @MockitoBean private FinanceiroExcelExportService financeiroExcelExportService;
    @MockitoBean private FinanceiroExcelImportService financeiroExcelImportService;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void listAll_returnsOk() throws Exception {
        when(financeiroService.findAll((Pageable)org.mockito.Mockito.any())).thenReturn(Page.empty());
        mockMvc.perform(get("/v1/financeiros"))
                .andExpect(status().isOk());
    }
}
