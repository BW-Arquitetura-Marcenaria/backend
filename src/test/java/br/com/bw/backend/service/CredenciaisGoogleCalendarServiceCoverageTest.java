package br.com.bw.backend.service;

import br.com.bw.backend.entity.CredenciaisGoogleCalendar;
import br.com.bw.backend.repository.CredenciaisGoogleCalendarRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CredenciaisGoogleCalendarServiceCoverageTest {

    @Test
    void createsAndUpdatesEncryptedCredentials() {
        var repository = mock(CredenciaisGoogleCalendarRepository.class);
        var encryption = mock(GoogleTokenEncryptionService.class);
        when(repository.findFirstByOrderByIdAsc()).thenReturn(Optional.empty());
        when(encryption.encrypt("refresh")).thenReturn("encrypted-refresh");
        var service = new CredenciaisGoogleCalendarService(repository, encryption);
        service.saveOrUpdate("refresh", "calendar");

        var captor = org.mockito.ArgumentCaptor.forClass(CredenciaisGoogleCalendar.class);
        verify(repository).save(captor.capture());
        assertEquals("encrypted-refresh", captor.getValue().getTokenAtualizacaoCriptografado());
        assertEquals("calendar", captor.getValue().getEscopo());

        var stored = new CredenciaisGoogleCalendar();
        when(repository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(stored));
        when(encryption.encrypt("rotated")).thenReturn("encrypted-rotated");
        service.saveOrUpdate("rotated", "calendar.readonly");
        assertEquals("encrypted-rotated", stored.getTokenAtualizacaoCriptografado());
        assertEquals("calendar.readonly", stored.getEscopo());
        verify(repository, times(2)).save(any(CredenciaisGoogleCalendar.class));
    }

    @Test
    void returnsOptionalSyncTokenAndGracefullyHandlesMissingCredentials() {
        var repository = mock(CredenciaisGoogleCalendarRepository.class);
        var encryption = mock(GoogleTokenEncryptionService.class);
        var service = new CredenciaisGoogleCalendarService(repository, encryption);
        when(repository.findFirstByOrderByIdAsc()).thenReturn(Optional.empty());

        assertTrue(service.getSyncToken().isEmpty());
        assertThrows(IllegalStateException.class, service::getRefreshToken);
        service.saveSyncToken("ignored");
        verify(repository, never()).save(any());

        var credential = new CredenciaisGoogleCalendar();
        credential.setSyncToken("cursor");
        when(repository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(credential));
        assertEquals(Optional.of("cursor"), service.getSyncToken());
    }

    @Test
    void rejectsBlankRefreshTokenAndScope() {
        var service = new CredenciaisGoogleCalendarService(
                mock(CredenciaisGoogleCalendarRepository.class), mock(GoogleTokenEncryptionService.class));
        assertThrows(IllegalArgumentException.class, () -> service.saveOrUpdate(" ", "scope"));
        assertThrows(IllegalArgumentException.class, () -> service.saveOrUpdate(null, "scope"));
        assertThrows(IllegalArgumentException.class, () -> service.saveOrUpdate("token", " "));
        assertThrows(IllegalArgumentException.class, () -> service.saveOrUpdate("token", null));
    }
}
