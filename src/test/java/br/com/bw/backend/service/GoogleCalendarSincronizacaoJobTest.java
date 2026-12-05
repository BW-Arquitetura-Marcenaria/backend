package br.com.bw.backend.service;

import br.com.bw.backend.dto.response.GoogleCalendarSincronizacaoGetResponseDTO;
import br.com.bw.backend.dto.response.GoogleCalendarEventoAlteradoGetResponseDTO;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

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
}
