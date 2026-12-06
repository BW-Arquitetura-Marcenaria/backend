package br.com.bw.backend.controller;

import br.com.bw.backend.service.FinanceiroService;
import br.com.bw.backend.service.FinanceiroExcelExportService;
import br.com.bw.backend.service.FinanceiroExcelImportService;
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

@WebMvcTest(FinanceiroController.class)
@AutoConfigureMockMvc(addFilters = false)
public class FinanceiroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private FinanceiroService financeiroService;
    @MockBean private FinanceiroExcelExportService financeiroExcelExportService;
    @MockBean private FinanceiroExcelImportService financeiroExcelImportService;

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
