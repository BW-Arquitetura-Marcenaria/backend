package br.com.bw.backend.controller;

import br.com.bw.backend.service.CredenciaisGoogleCalendarService;
import br.com.bw.backend.service.EstadoOAuthGoogleService;
import br.com.bw.backend.security.JwtService;
import br.com.bw.backend.config.GoogleCalendarProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(GoogleCalendarOAuthCallbackController.class)
@AutoConfigureMockMvc(addFilters = false)
public class GoogleCalendarOAuthCallbackControllerTest {
    @MockitoBean private GoogleCalendarProperties googleCalendarProperties;
    @MockitoBean private JwtService jwtService;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private EstadoOAuthGoogleService estadoOAuthGoogleService;
    @MockitoBean private CredenciaisGoogleCalendarService credenciaisGoogleCalendarService;

    @Test void contextLoads() { assertNotNull(mockMvc); }
}
