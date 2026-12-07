package br.com.bw.backend.controller;

import br.com.bw.backend.config.GoogleCalendarProperties;
import br.com.bw.backend.service.CredenciaisGoogleCalendarService;
import br.com.bw.backend.service.EstadoOAuthGoogleService;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.springframework.http.HttpStatus;

import java.security.GeneralSecurityException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GoogleCalendarOAuthCallbackFailureCoverageTest {

    @Test
    void rejectsMissingStateBrowserBindingAndAuthorizationCode() {
        EstadoOAuthGoogleService state = mock(EstadoOAuthGoogleService.class);
        GoogleCalendarOAuthCallbackController controller = new GoogleCalendarOAuthCallbackController(
                state, properties(), mock(CredenciaisGoogleCalendarService.class));
        HttpServletResponse servletResponse = mock(HttpServletResponse.class);

        assertEquals(HttpStatus.BAD_REQUEST,
                controller.callback("code", null, null, "browser", servletResponse)
                        .getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.callback("code", "state", null, null, servletResponse)
                        .getStatusCode());
        when(state.consumeState(anyString(), anyString())).thenReturn(true);
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.callback(null, "state", null, "browser", servletResponse)
                        .getStatusCode());
        verify(state, never()).consumeState(null, "browser");
    }

    @Test
    void returnsBadGatewayWhenGoogleTransportCannotBeCreated() throws Exception {
        EstadoOAuthGoogleService state = mock(EstadoOAuthGoogleService.class);
        GoogleCalendarOAuthCallbackController controller = new GoogleCalendarOAuthCallbackController(
                state, properties(), mock(CredenciaisGoogleCalendarService.class));
        when(state.consumeState(anyString(), anyString())).thenReturn(true);

        try (var transport = mockStatic(GoogleNetHttpTransport.class)) {
            transport.when(GoogleNetHttpTransport::newTrustedTransport)
                    .thenThrow(new GeneralSecurityException("TLS transport unavailable"));

            var response = controller.callback(
                    "authorization-code", "state", null, "browser",
                    mock(HttpServletResponse.class));

            assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        }
    }

    @Test
    void usesConfiguredScopeWhenGoogleOmitsScope() throws Exception {
        EstadoOAuthGoogleService state = mock(EstadoOAuthGoogleService.class);
        CredenciaisGoogleCalendarService credentials =
                mock(CredenciaisGoogleCalendarService.class);
        GoogleCalendarProperties properties = properties();
        GoogleCalendarOAuthCallbackController controller =
                new GoogleCalendarOAuthCallbackController(state, properties, credentials);
        when(state.consumeState(anyString(), anyString())).thenReturn(true);
        GoogleTokenResponse tokens = new GoogleTokenResponse();
        tokens.setRefreshToken("refresh-token");

        try (var transport = mockStatic(GoogleNetHttpTransport.class);
             MockedConstruction<GoogleAuthorizationCodeTokenRequest> requests =
                     mockConstruction(GoogleAuthorizationCodeTokenRequest.class,
                             (request, context) -> when(request.execute()).thenReturn(tokens))) {
            transport.when(GoogleNetHttpTransport::newTrustedTransport)
                    .thenReturn(mock(NetHttpTransport.class));

            var response = controller.callback(
                    "authorization-code", "state", null, "browser",
                    mock(HttpServletResponse.class));

            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(credentials).saveOrUpdate("refresh-token", "calendar.readonly");
        }
    }

    @Test
    void persistsScopeReturnedByGoogle() throws Exception {
        EstadoOAuthGoogleService state = mock(EstadoOAuthGoogleService.class);
        CredenciaisGoogleCalendarService credentials =
                mock(CredenciaisGoogleCalendarService.class);
        GoogleCalendarOAuthCallbackController controller =
                new GoogleCalendarOAuthCallbackController(state, properties(), credentials);
        when(state.consumeState(anyString(), anyString())).thenReturn(true);
        GoogleTokenResponse tokens = new GoogleTokenResponse();
        tokens.setRefreshToken("refresh-token");
        tokens.setScope("calendar.events");

        try (var transport = mockStatic(GoogleNetHttpTransport.class);
             MockedConstruction<GoogleAuthorizationCodeTokenRequest> requests =
                     mockConstruction(GoogleAuthorizationCodeTokenRequest.class,
                             (request, context) -> when(request.execute()).thenReturn(tokens))) {
            transport.when(GoogleNetHttpTransport::newTrustedTransport)
                    .thenReturn(mock(NetHttpTransport.class));

            var response = controller.callback(
                    "authorization-code", "state", null, "browser",
                    mock(HttpServletResponse.class));

            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(credentials).saveOrUpdate("refresh-token", "calendar.events");
        }
    }

    @Test
    void rejectsBlankRefreshTokenFromGoogle() throws Exception {
        EstadoOAuthGoogleService state = mock(EstadoOAuthGoogleService.class);
        GoogleCalendarOAuthCallbackController controller =
                new GoogleCalendarOAuthCallbackController(
                        state, properties(), mock(CredenciaisGoogleCalendarService.class));
        when(state.consumeState(anyString(), anyString())).thenReturn(true);
        GoogleTokenResponse tokens = new GoogleTokenResponse();
        tokens.setRefreshToken(" ");

        try (var transport = mockStatic(GoogleNetHttpTransport.class);
             MockedConstruction<GoogleAuthorizationCodeTokenRequest> requests =
                     mockConstruction(GoogleAuthorizationCodeTokenRequest.class,
                             (request, context) -> when(request.execute()).thenReturn(tokens))) {
            transport.when(GoogleNetHttpTransport::newTrustedTransport)
                    .thenReturn(mock(NetHttpTransport.class));

            var response = controller.callback(
                    "authorization-code", "state", null, "browser",
                    mock(HttpServletResponse.class));

            assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        }
    }

    private static GoogleCalendarProperties properties() {
        GoogleCalendarProperties properties = new GoogleCalendarProperties();
        properties.setClientId("client-id");
        properties.setClientSecret("client-secret");
        properties.setRedirectUri("https://example.test/callback");
        properties.setScope("calendar.readonly");
        return properties;
    }
}
