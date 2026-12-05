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
}
