package br.com.bw.backend.service;

import br.com.bw.backend.config.GoogleCalendarProperties;
import br.com.bw.backend.exception.BusinessValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.security.GeneralSecurityException;

class GoogleCalendarServiceMinimalTest {

    @Test
    void createEvent_validates_request() {
        GoogleCalendarProperties props = mock(GoogleCalendarProperties.class);
        when(props.getTimezone()).thenReturn("UTC");
        when(props.getClientId()).thenReturn("c");
        when(props.getClientSecret()).thenReturn("s");
        when(props.getCalendarId()).thenReturn("cal");

        CredenciaisGoogleCalendarService cred = mock(CredenciaisGoogleCalendarService.class);
        when(cred.getRefreshToken()).thenThrow(new IllegalStateException());

        var svc = new GoogleCalendarService(props, cred);

        assertThrows(BusinessValidationException.class, () -> svc.createEvent(null));
    }
}
