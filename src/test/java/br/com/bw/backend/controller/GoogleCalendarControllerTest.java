package br.com.bw.backend.controller;

import br.com.bw.backend.service.GoogleCalendarService;
import br.com.bw.backend.service.CredenciaisGoogleCalendarService;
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


@WebMvcTest(GoogleCalendarController.class)
@AutoConfigureMockMvc(addFilters = false)
public class GoogleCalendarControllerTest {
    @MockitoBean private JwtService jwtService;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private GoogleCalendarService googleCalendarService;
    @MockitoBean private CredenciaisGoogleCalendarService credenciaisGoogleCalendarService;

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
