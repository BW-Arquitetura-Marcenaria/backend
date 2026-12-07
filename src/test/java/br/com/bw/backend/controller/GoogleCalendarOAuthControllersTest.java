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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GoogleCalendarOAuthControllersTest {

    @Test
    void authorizeCreatesStateUrlAndSecureCookie() {
        EstadoOAuthGoogleService stateService = mock(EstadoOAuthGoogleService.class);
        GoogleCalendarProperties properties = properties();
        when(stateService.generateRandomValue()).thenReturn("csrf-state", "browser-link");
        GoogleCalendarOAuthController controller =
                new GoogleCalendarOAuthController(stateService, properties);

        var response = controller.authorize();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().authorizationUrl().contains("client_id=client"));
        assertTrue(response.getBody().authorizationUrl().contains("state=csrf-state"));
        assertTrue(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE).contains("HttpOnly"));
        assertTrue(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE).contains("Secure"));
        verify(stateService).createState("csrf-state", "browser-link");
    }

    @Test
    void callbackRejectsInvalidStateDenialAndMissingCodeAndClearsCookie() {
        EstadoOAuthGoogleService stateService = mock(EstadoOAuthGoogleService.class);
        HttpServletResponse servletResponse = mock(HttpServletResponse.class);
        GoogleCalendarOAuthCallbackController controller = new GoogleCalendarOAuthCallbackController(
                stateService, properties(), mock(CredenciaisGoogleCalendarService.class));
        when(stateService.consumeState(anyString(), anyString())).thenReturn(false, true, true);

        var invalidState = controller.callback("code", "state", null, "binding", servletResponse);
        var denied = controller.callback("code", "state", "access_denied", "binding", servletResponse);
        var missingCode = controller.callback("  ", "state", null, "binding", servletResponse);

        assertEquals(HttpStatus.BAD_REQUEST, invalidState.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, denied.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, missingCode.getStatusCode());
        verify(servletResponse, org.mockito.Mockito.times(3))
                .addHeader(org.mockito.ArgumentMatchers.eq(HttpHeaders.SET_COOKIE), anyString());
    }

    @Test
    void callbackHandlesMissingRefreshTokenAndSuccessfulCredentialSave() throws Exception {
        EstadoOAuthGoogleService stateService = mock(EstadoOAuthGoogleService.class);
        CredenciaisGoogleCalendarService credentials = mock(CredenciaisGoogleCalendarService.class);
        GoogleCalendarProperties properties = properties();
        HttpServletResponse servletResponse = mock(HttpServletResponse.class);
        GoogleCalendarOAuthCallbackController controller =
                new GoogleCalendarOAuthCallbackController(stateService, properties, credentials);
        when(stateService.consumeState(anyString(), anyString())).thenReturn(true, true);

        try (var transport = mockStatic(GoogleNetHttpTransport.class)) {
            transport.when(GoogleNetHttpTransport::newTrustedTransport)
                    .thenReturn(mock(NetHttpTransport.class));
            try (MockedConstruction<GoogleAuthorizationCodeTokenRequest> requests =
                         mockConstruction(GoogleAuthorizationCodeTokenRequest.class,
                                 (request, context) -> when(request.execute())
                                         .thenReturn(new GoogleTokenResponse()))) {
                var noRefreshToken = controller.callback(
                        "code", "state", null, "binding", servletResponse);
                assertEquals(HttpStatus.BAD_GATEWAY, noRefreshToken.getStatusCode());
            }
        }

        GoogleTokenResponse tokens = new GoogleTokenResponse();
        tokens.setRefreshToken("refresh-token");
        tokens.setScope(null);
        try (var transport = mockStatic(GoogleNetHttpTransport.class);
             MockedConstruction<GoogleAuthorizationCodeTokenRequest> requests =
                     mockConstruction(GoogleAuthorizationCodeTokenRequest.class,
                             (request, context) -> when(request.execute()).thenReturn(tokens))) {
            transport.when(GoogleNetHttpTransport::newTrustedTransport)
                    .thenReturn(mock(NetHttpTransport.class));
            var connected = controller.callback("code", "state", null, "binding", servletResponse);
            assertEquals(HttpStatus.OK, connected.getStatusCode());
            verify(credentials).saveOrUpdate("refresh-token", "calendar.readonly");
        }
    }

    @Test
    void callbackConvertsGoogleRequestErrorsToBadGateway() throws Exception {
        EstadoOAuthGoogleService stateService = mock(EstadoOAuthGoogleService.class);
        GoogleCalendarOAuthCallbackController controller = new GoogleCalendarOAuthCallbackController(
                stateService, properties(), mock(CredenciaisGoogleCalendarService.class));
        when(stateService.consumeState(anyString(), anyString())).thenReturn(true);

        try (var transport = mockStatic(GoogleNetHttpTransport.class);
             MockedConstruction<GoogleAuthorizationCodeTokenRequest> requests =
                     mockConstruction(GoogleAuthorizationCodeTokenRequest.class,
                             (request, context) -> when(request.execute())
                                     .thenThrow(new IOException("network unavailable")))) {
            transport.when(GoogleNetHttpTransport::newTrustedTransport)
                    .thenReturn(mock(NetHttpTransport.class));

            var response = controller.callback("code", "state", null, "binding",
                    mock(HttpServletResponse.class));

            assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        }
    }

    private static GoogleCalendarProperties properties() {
        GoogleCalendarProperties properties = new GoogleCalendarProperties();
        properties.setClientId("client@example.com");
        properties.setClientSecret("secret");
        properties.setRedirectUri("https://example.com/callback");
        properties.setScope("calendar.readonly");
        properties.setCookieSecure(true);
        return properties;
    }
}
