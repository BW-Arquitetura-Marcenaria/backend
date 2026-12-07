package br.com.bw.backend.exception;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ExceptionTypesTest {

    @Test
    void apiErrorResponseConvenienceConstructorsPopulateDetails() {
        ApiErrorResponse withoutDetails = new ApiErrorResponse(400, "Bad Request", "invalid", "/path");
        ApiErrorResponse withDetails = new ApiErrorResponse(
                400, "Bad Request", "invalid", "/path", List.of("name: required"));

        assertNotNull(withoutDetails.timestamp());
        assertEquals(400, withoutDetails.status());
        assertEquals("invalid", withoutDetails.message());
        assertEquals("/path", withoutDetails.path());
        assertNull(withoutDetails.details());
        assertNotNull(withDetails.timestamp());
        assertEquals(List.of("name: required"), withDetails.details());
    }

    @Test
    void exceptionTypesPreserveMessagesAndCauses() {
        RuntimeException cause = new RuntimeException("cause");
        assertEquals("invalid", new BusinessValidationException("invalid").getMessage());
        assertEquals("conflict", new ConflictException("conflict").getMessage());
        assertEquals("missing", new NotFoundException("missing").getMessage());
        assertEquals("unauthorized", new UnauthorizedException("unauthorized").getMessage());
        assertEquals("disconnected", new GoogleCalendarDesconectadoException("disconnected").getMessage());
        assertEquals("invalid token", new GoogleCalendarSyncTokenInvalidoException("invalid token").getMessage());

        ClicksignIntegrationException clicksign = new ClicksignIntegrationException("clicksign", cause);
        assertEquals("clicksign", clicksign.getMessage());
        assertSame(cause, clicksign.getCause());

        GoogleCalendarIntegrationException google = new GoogleCalendarIntegrationException("google", cause);
        assertEquals("google", google.getMessage());
        assertSame(cause, google.getCause());

        ClicksignIntegrationException withoutCause = new ClicksignIntegrationException("clicksign");
        assertEquals("clicksign", withoutCause.getMessage());
        assertNull(withoutCause.getCause());
    }
}
