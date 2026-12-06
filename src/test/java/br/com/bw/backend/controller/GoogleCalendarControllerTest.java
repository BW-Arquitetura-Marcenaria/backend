package br.com.bw.backend.controller;

import br.com.bw.backend.service.GoogleCalendarService;
import br.com.bw.backend.service.CredenciaisGoogleCalendarService;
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


@WebMvcTest(GoogleCalendarController.class)
@AutoConfigureMockMvc(addFilters = false)
public class GoogleCalendarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private GoogleCalendarService googleCalendarService;
    @MockBean private CredenciaisGoogleCalendarService credenciaisGoogleCalendarService;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void listCalendars_returnsOk() throws Exception {
        when(googleCalendarService.listCalendars()).thenReturn(List.of());
        mockMvc.perform(get("/v1/api/admin/google-calendar/calendarios"))
                .andExpect(status().isOk());
    }
}
