package br.com.bw.backend.service;

import br.com.bw.backend.config.GoogleCalendarProperties;
import br.com.bw.backend.dto.request.GoogleCalendarEventoPostRequestDTO;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.exception.GoogleCalendarDesconectadoException;
import br.com.bw.backend.exception.GoogleCalendarSyncTokenInvalidoException;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.http.HttpHeaders;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.*;
import com.google.auth.oauth2.UserCredentials;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GoogleCalendarCoverageTest {
    private final GoogleCalendarProperties properties = mock(GoogleCalendarProperties.class);
    private final CredenciaisGoogleCalendarService credentials = mock(CredenciaisGoogleCalendarService.class);
    private final GoogleCalendarService service = spy(new GoogleCalendarService(properties, credentials));
    private final Calendar client = mock(Calendar.class, RETURNS_DEEP_STUBS);

    @Test
    void disconnectedClientAndInvalidEvents() {
        when(credentials.getRefreshToken()).thenThrow(new IllegalStateException());
        assertThrows(GoogleCalendarDesconectadoException.class, service::getClient);
        LocalDateTime start = LocalDateTime.of(2025, 1, 1, 10, 0);
        assertThrows(BusinessValidationException.class, () -> service.createEvent(
                new GoogleCalendarEventoPostRequestDTO("title", null, start, start)));
    }

    @Test
    void buildsClientWithRefreshedCredentialsWithoutNetworkAccess() throws Exception {
        when(credentials.getRefreshToken()).thenReturn("refresh-token");
        when(properties.getClientId()).thenReturn("client");
        when(properties.getClientSecret()).thenReturn("secret");
        NetHttpTransport transport = mock(NetHttpTransport.class);

        try (var trustedTransport = mockStatic(GoogleNetHttpTransport.class);
             var userCredentials = mockConstruction(UserCredentials.class)) {
            trustedTransport.when(GoogleNetHttpTransport::newTrustedTransport).thenReturn(transport);

            Calendar result = service.getClient();

            assertNotNull(result);
            assertEquals(1, userCredentials.constructed().size());
            verify(userCredentials.constructed().get(0)).refresh();
        }
    }

    @Test
    void convertsCredentialRefreshFailureToDisconnectedException() throws Exception {
        when(credentials.getRefreshToken()).thenReturn("refresh-token");
        when(properties.getClientId()).thenReturn("client");
        when(properties.getClientSecret()).thenReturn("secret");

        try (var userCredentials = mockConstruction(UserCredentials.class,
                (credential, context) -> doThrow(new IOException("refresh failed"))
                        .when(credential).refresh())) {
            assertThrows(GoogleCalendarDesconectadoException.class, service::getClient);
        }
    }

    @Test
    void listsCreatesAndDeletes() throws Exception {
        when(properties.getTimezone()).thenReturn("UTC");
        when(properties.getCalendarId()).thenReturn("calendar");
        doReturn(client).when(service).getClient();
        when(client.calendarList().list().execute()).thenReturn(new CalendarList().setItems(
                List.of(
                        new CalendarListEntry().setId("id").setSummary("Main").setTimeZone("UTC").setPrimary(true),
                        new CalendarListEntry().setId("secondary").setPrimary(false),
                        new CalendarListEntry().setId("unknown").setPrimary(null))));
        assertTrue(service.listCalendars().get(0).principal());
        assertFalse(service.listCalendars().get(1).principal());
        assertFalse(service.listCalendars().get(2).principal());
        Event created = new Event().setId("event").setSummary("Meeting").setHtmlLink("link");
        when(client.events().insert(eq("calendar"), any(Event.class)).execute()).thenReturn(created);
        LocalDateTime start = LocalDateTime.of(2025, 1, 1, 10, 0);
        assertEquals("event", service.createEvent(new GoogleCalendarEventoPostRequestDTO(" Meeting ", "description", start, start.plusHours(1))).id());
        service.deleteEvent(null);
        service.deleteEvent(" ");
        service.deleteEvent("event");
        verify(client.events()).delete("calendar", "event");
    }

    @Test
    void rejectsMissingEventFieldsAndInvalidTimeOrder() {
        LocalDateTime start = LocalDateTime.of(2025, 1, 1, 10, 0);

        assertThrows(BusinessValidationException.class, () -> service.createEvent(null));
        assertThrows(BusinessValidationException.class, () -> service.createEvent(
                new GoogleCalendarEventoPostRequestDTO(" ", null, start, start.plusHours(1))));
        assertThrows(BusinessValidationException.class, () -> service.createEvent(
                new GoogleCalendarEventoPostRequestDTO(null, null, start, start.plusHours(1))));
        assertThrows(BusinessValidationException.class, () -> service.createEvent(
                new GoogleCalendarEventoPostRequestDTO("title", null, null, start)));
        assertThrows(BusinessValidationException.class, () -> service.createEvent(
                new GoogleCalendarEventoPostRequestDTO("title", null, start, null)));
        assertThrows(BusinessValidationException.class, () -> service.createEvent(
                new GoogleCalendarEventoPostRequestDTO("title", null, start, start.minusMinutes(1))));
    }

    @Test
    void synchronizesPagesAndHandlesExpiredToken() throws Exception {
        when(properties.getTimezone()).thenReturn("UTC");
        when(properties.getCalendarId()).thenReturn("calendar");
        doReturn(client).when(service).getClient();
        Calendar.Events.List request = mock(Calendar.Events.List.class);
        when(client.events().list("calendar")).thenReturn(request);
        when(request.setSingleEvents(true)).thenReturn(request);
        when(request.setSyncToken(anyString())).thenReturn(request);
        when(request.setPageToken(anyString())).thenReturn(request);
        Event event = new Event().setId("event").setStatus("confirmed")
                .setStart(new EventDateTime().setDateTime(new DateTime("2025-01-01T10:00:00Z")))
                .setEnd(new EventDateTime().setDate(new DateTime("2025-01-02")));
        Event allDayEvent = new Event().setId("all-day")
                .setStart(new EventDateTime().setDate(new DateTime("2025-01-03")))
                .setEnd(new EventDateTime());
        when(request.execute()).thenReturn(new Events().setItems(List.of(event, new Event(), allDayEvent))
                        .setNextPageToken("next"))
                .thenReturn(new Events().setNextSyncToken("sync"));
        var result = service.synchronizeChanges("previous");
        assertEquals(3, result.eventos().size());
        assertEquals(LocalDateTime.of(2025, 1, 1, 10, 0), result.eventos().get(0).inicio());
        assertNull(result.eventos().get(1).inicio());
        assertEquals(LocalDateTime.of(2025, 1, 3, 0, 0), result.eventos().get(2).inicio());
        assertNull(result.eventos().get(2).fim());
        assertEquals("sync", result.proximoSyncToken());
        verify(request).setPageToken("next");
        when(request.execute()).thenThrow(new GoogleJsonResponseException(
                new GoogleJsonResponseException.Builder(410, "gone", new HttpHeaders()), null));
        assertThrows(GoogleCalendarSyncTokenInvalidoException.class, () -> service.synchronizeChanges(null));
        doThrow(new GoogleJsonResponseException(
                new GoogleJsonResponseException.Builder(500, "error", new HttpHeaders()), null)).when(request).execute();
        assertThrows(GoogleJsonResponseException.class, () -> service.synchronizeChanges(null));
    }
}
