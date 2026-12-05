package br.com.bw.backend.service;

import br.com.bw.backend.entity.CredenciaisGoogleCalendar;
import br.com.bw.backend.repository.CredenciaisGoogleCalendarRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CredenciaisGoogleCalendarServiceTest {

    @Test
    void saveOrUpdate_rejects_invalid_inputs() {
        var repo = mock(CredenciaisGoogleCalendarRepository.class);
        var enc = mock(GoogleTokenEncryptionService.class);
        var svc = new CredenciaisGoogleCalendarService(repo, enc);

        assertThrows(IllegalArgumentException.class, () -> svc.saveOrUpdate(null, "scope"));
        assertThrows(IllegalArgumentException.class, () -> svc.saveOrUpdate("token", ""));
    }

    @Test
    void getRefreshToken_delegates_to_encryption() {
        var repo = mock(CredenciaisGoogleCalendarRepository.class);
        var enc = mock(GoogleTokenEncryptionService.class);
        var cred = new CredenciaisGoogleCalendar();
        cred.setTokenAtualizacaoCriptografado("enc");

        when(repo.findFirstByOrderByIdAsc()).thenReturn(Optional.of(cred));
        when(enc.decrypt("enc")).thenReturn("plain");

        var svc = new CredenciaisGoogleCalendarService(repo, enc);
        assertEquals("plain", svc.getRefreshToken());
    }

    @Test
    void saveSyncToken_updates_existing() {
        var repo = mock(CredenciaisGoogleCalendarRepository.class);
        var enc = mock(GoogleTokenEncryptionService.class);
        var cred = new CredenciaisGoogleCalendar();
        when(repo.findFirstByOrderByIdAsc()).thenReturn(Optional.of(cred));

        var svc = new CredenciaisGoogleCalendarService(repo, enc);
        svc.saveSyncToken("sync");

        verify(repo).save(cred);
        assertEquals("sync", cred.getSyncToken());
    }
}
