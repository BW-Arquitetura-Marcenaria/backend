package br.com.bw.backend.service;

import br.com.bw.backend.dto.response.GoogleCalendarSincronizacaoGetResponseDTO;
import br.com.bw.backend.dto.response.GoogleCalendarEventoAlteradoGetResponseDTO;
import br.com.bw.backend.exception.GoogleCalendarDesconectadoException;
import br.com.bw.backend.exception.GoogleCalendarSyncTokenInvalidoException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class GoogleCalendarSincronizacaoJobTest {

    @Test
    void synchronize_processes_events_and_saves_sync_token() throws GeneralSecurityException, IOException {
        var google = mock(GoogleCalendarService.class);
        var cred = mock(CredenciaisGoogleCalendarService.class);
        var agendamento = mock(AgendamentoService.class);

        var job = new GoogleCalendarSincronizacaoJob(google, cred, agendamento);

        var evento = new GoogleCalendarEventoAlteradoGetResponseDTO("id", "status", null, null);
        when(cred.getSyncToken()).thenReturn(java.util.Optional.of("old"));
        when(google.synchronizeChanges("old")).thenReturn(new GoogleCalendarSincronizacaoGetResponseDTO(List.of(evento), "next"));

        job.synchronize();

        verify(agendamento).reconcileWithGoogle(evento);
        verify(cred).saveSyncToken("next");
    }

    @Test
    void synchronizeResetsExpiredTokenAndHandlesEmptyResult() throws GeneralSecurityException, IOException {
        var google = mock(GoogleCalendarService.class);
        var cred = mock(CredenciaisGoogleCalendarService.class);
        var agendamento = mock(AgendamentoService.class);
        var job = new GoogleCalendarSincronizacaoJob(google, cred, agendamento);
        when(cred.getSyncToken()).thenReturn(Optional.of("expired"));
        when(google.synchronizeChanges("expired"))
                .thenThrow(new GoogleCalendarSyncTokenInvalidoException("expired"));
        when(google.synchronizeChanges(null))
                .thenReturn(new GoogleCalendarSincronizacaoGetResponseDTO(List.of(), "new-token"));

        job.synchronize();

        verify(cred).saveSyncToken(null);
        verify(google).synchronizeChanges(null);
        verify(cred).saveSyncToken("new-token");
        verifyNoInteractions(agendamento);
    }

    @Test
    void synchronizeIgnoresDisconnectedCalendar() throws GeneralSecurityException, IOException {
        var google = mock(GoogleCalendarService.class);
        var cred = mock(CredenciaisGoogleCalendarService.class);
        var agendamento = mock(AgendamentoService.class);
        var job = new GoogleCalendarSincronizacaoJob(google, cred, agendamento);
        when(cred.getSyncToken()).thenReturn(Optional.empty());
        when(google.synchronizeChanges(null))
                .thenThrow(new GoogleCalendarDesconectadoException("disconnected"));

        assertDoesNotThrow(job::synchronize);

        verify(cred, never()).saveSyncToken(any());
        verifyNoInteractions(agendamento);
    }

    @Test
    void synchronizeContainsUnexpectedFailures() throws GeneralSecurityException, IOException {
        var google = mock(GoogleCalendarService.class);
        var cred = mock(CredenciaisGoogleCalendarService.class);
        var agendamento = mock(AgendamentoService.class);
        var job = new GoogleCalendarSincronizacaoJob(google, cred, agendamento);
        when(cred.getSyncToken()).thenReturn(Optional.empty());
        when(google.synchronizeChanges(null)).thenThrow(new IllegalStateException("unexpected"));

        assertDoesNotThrow(job::synchronize);

        verify(cred, never()).saveSyncToken(any());
        verifyNoInteractions(agendamento);
    }
}
