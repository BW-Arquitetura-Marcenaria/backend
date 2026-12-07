package br.com.bw.backend.service;

import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.repository.AgendamentoRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;

class AgendamentoServiceMinimalTest {

    @Test
    void validatePeriod_throws_for_missing_title() {
        var repo = mock(AgendamentoRepository.class);
        var usuarioRepo = mock(UsuarioRepository.class);
        var mapper = mock(br.com.bw.backend.mapper.AgendamentoMapper.class);
        var google = mock(GoogleCalendarService.class);

        var svc = new AgendamentoService(repo, usuarioRepo, mapper, google);

        assertThrows(BusinessValidationException.class,
                () -> svc.request(1, "", "d", LocalDateTime.now(), LocalDateTime.now().plusHours(1)));
    }

    @Test
    void validateScheduleConflict_throws_when_conflict() {
        var repo = mock(AgendamentoRepository.class);
        when(repo.existeConflitoDeHorario(any(), any(), any())).thenReturn(true);

        var usuarioRepo = mock(UsuarioRepository.class);
        var mapper = mock(br.com.bw.backend.mapper.AgendamentoMapper.class);
        var google = mock(GoogleCalendarService.class);

        var svc = new AgendamentoService(repo, usuarioRepo, mapper, google);

        assertThrows(BusinessValidationException.class,
                () -> svc.request(1, "t", "d", LocalDateTime.now(), LocalDateTime.now().plusHours(1)));
    }
}
