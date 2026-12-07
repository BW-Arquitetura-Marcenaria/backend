package br.com.bw.backend.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.WebRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalErrorHandlerAdviceTest {

    private final GlobalErrorHandlerAdvice handler = new GlobalErrorHandlerAdvice();
    private WebRequest request;

    @BeforeEach
    void setUp() {
        request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test/path");
    }

    @Test
    void mapsApplicationExceptionsToTheirHttpStatuses() {
        assertError(handler.handleNotFoundException(new NotFoundException("missing"), request),
                HttpStatus.NOT_FOUND, "Not Found", "missing");
        assertError(handler.handleConflictException(new ConflictException("conflict"), request),
                HttpStatus.CONFLICT, "Conflict", "conflict");
        assertError(handler.handleBusinessValidationException(
                        new BusinessValidationException("invalid"), request),
                HttpStatus.BAD_REQUEST, "Bad Request", "invalid");
        assertError(handler.handleGoogleCalendarDesconectadoException(
                        new GoogleCalendarDesconectadoException("disconnected"), request),
                HttpStatus.FAILED_DEPENDENCY, "Failed Dependency", "disconnected");
        assertError(handler.handleGoogleCalendarIntegrationException(
                        new GoogleCalendarIntegrationException("calendar failed", new RuntimeException()), request),
                HttpStatus.BAD_GATEWAY, "Bad Gateway", "calendar failed");
        assertError(handler.handleClicksignIntegrationException(
                        new ClicksignIntegrationException("signing failed", new RuntimeException()), request),
                HttpStatus.BAD_GATEWAY, "Bad Gateway", "signing failed");
        assertError(handler.handleUnauthorizedException(new UnauthorizedException("denied"), request),
                HttpStatus.UNAUTHORIZED, "Unauthorized", "denied");
    }

    private static void assertError(
            org.springframework.http.ResponseEntity<ApiErrorResponse> response,
            HttpStatus status,
            String error,
            String message) {
        assertEquals(status, response.getStatusCode());
        assertEquals(status.value(), response.getBody().status());
        assertEquals(error, response.getBody().error());
        assertEquals(message, response.getBody().message());
        assertEquals("/test/path", response.getBody().path());
    }
}
