package br.com.bw.backend.service;

import br.com.bw.backend.dto.response.GoogleCalendarEventoAlteradoGetResponseDTO;
import br.com.bw.backend.dto.response.GoogleCalendarEventoPostResponseDTO;
import br.com.bw.backend.entity.Agendamento;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.StatusAgendamento;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.exception.GoogleCalendarDesconectadoException;
import br.com.bw.backend.exception.GoogleCalendarIntegrationException;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.mapper.AgendamentoMapper;
import br.com.bw.backend.repository.AgendamentoRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AgendamentoServiceTest {
    private final AgendamentoRepository schedules = mock(AgendamentoRepository.class);
    private final UsuarioRepository users = mock(UsuarioRepository.class);
    private final AgendamentoMapper mapper = mock(AgendamentoMapper.class);
    private final GoogleCalendarService calendar = mock(GoogleCalendarService.class);
    private final AgendamentoService service = new AgendamentoService(schedules, users, mapper, calendar);
    private final LocalDateTime start = LocalDateTime.of(2026, 5, 1, 10, 0);
    private final LocalDateTime end = start.plusHours(1);

    private Agendamento schedule() {
        return Agendamento.builder().id(10).titulo("Visita").descricao("Descrição")
                .inicio(start).fim(end).status(StatusAgendamento.PENDENTE).build();
    }

    @Test
    void requestValidatesInputAndConflictBeforeSaving() {
        assertThrows(BusinessValidationException.class, () -> service.request(1, null, "", start, end));
        assertThrows(BusinessValidationException.class, () -> service.request(1, " ", "", start, end));
        assertThrows(BusinessValidationException.class, () -> service.request(1, "Visita", "", null, end));
        assertThrows(BusinessValidationException.class, () -> service.request(1, "Visita", "", start, null));
        assertThrows(BusinessValidationException.class, () -> service.request(1, "Visita", "", start, start));
        when(schedules.existeConflitoDeHorario(eq(start), eq(end), anyList())).thenReturn(true, false, false);
        assertThrows(BusinessValidationException.class, () -> service.request(1, "Visita", "", start, end));
        assertThrows(NotFoundException.class, () -> service.request(1, "Visita", "", start, end));
        Usuario user = new Usuario();
        when(users.findById(1)).thenReturn(Optional.of(user));
        Agendamento appointment = schedule();
        when(mapper.toEntity(any())).thenReturn(appointment);
        when(schedules.save(appointment)).thenReturn(appointment);

        assertSame(appointment, service.request(1, "Visita", "Descrição", start, end));
        assertSame(user, appointment.getUsuario());
        assertEquals(StatusAgendamento.PENDENTE, appointment.getStatus());
        verify(schedules, times(3)).existeConflitoDeHorario(start, end,
                List.of(StatusAgendamento.PENDENTE, StatusAgendamento.APROVADO));
    }

    @Test
    void findAllAndAdminCreation() throws Exception {
        Agendamento appointment = schedule();
        Usuario admin = new Usuario();
        when(schedules.findAllByOrderByCriadoEmDesc()).thenReturn(List.of(appointment));
        assertEquals(List.of(appointment), service.findAll());
        assertThrows(NotFoundException.class,
                () -> service.createAndApproveAsAdmin(2, "Visita", "Descrição", start, end, "ok"));
        when(users.findById(2)).thenReturn(Optional.of(admin));
        when(mapper.toEntity(any())).thenReturn(appointment);
        when(calendar.createEvent(any())).thenReturn(new GoogleCalendarEventoPostResponseDTO("event", "Visita", "link"));
        when(schedules.saveAndFlush(appointment)).thenReturn(appointment);

        assertSame(appointment, service.createAndApproveAsAdmin(2, "Visita", "Descrição", start, end, "ok"));
        assertSame(admin, appointment.getUsuario());
        assertEquals(StatusAgendamento.APROVADO, appointment.getStatus());
        assertEquals("event", appointment.getGoogleEventId());
        assertEquals("ok", appointment.getObservacaoAdmin());
    }

    @Test
    void approveAndRejectEnforcePendingStatus() throws Exception {
        assertThrows(NotFoundException.class, () -> service.approve(10, "ok"));
        assertThrows(NotFoundException.class, () -> service.reject(10, "não"));
        Agendamento appointment = schedule();
        when(schedules.findById(10)).thenReturn(Optional.of(appointment));
        assertThrows(BusinessValidationException.class, () -> service.approve(10, "ok"));
        assertThrows(BusinessValidationException.class, () -> service.reject(10, "não"));
        when(schedules.atualizarStatusSeStatusAtualFor(10, StatusAgendamento.PENDENTE,
                StatusAgendamento.APROVADO, "ok")).thenReturn(1);
        when(calendar.createEvent(any())).thenReturn(new GoogleCalendarEventoPostResponseDTO("event", "Visita", "link"));
        when(schedules.saveAndFlush(appointment)).thenReturn(appointment);
        assertSame(appointment, service.approve(10, "ok"));
        assertEquals(StatusAgendamento.APROVADO, appointment.getStatus());
        assertEquals("event", appointment.getGoogleEventId());
        assertEquals("ok", appointment.getObservacaoAdmin());
        when(schedules.atualizarStatusSeStatusAtualFor(10, StatusAgendamento.PENDENTE,
                StatusAgendamento.RECUSADO, "não")).thenReturn(1);
        assertSame(appointment, service.reject(10, "não"));
        assertEquals(StatusAgendamento.RECUSADO, appointment.getStatus());
        assertEquals("não", appointment.getObservacaoAdmin());
    }

    @Test
    void calendarCreationPropagatesDisconnectedAndWrapsCheckedExceptions() throws Exception {
        Agendamento appointment = schedule();
        when(schedules.findById(10)).thenReturn(Optional.of(appointment));
        when(schedules.atualizarStatusSeStatusAtualFor(anyInt(), any(), any(), any())).thenReturn(1);
        var disconnected = new GoogleCalendarDesconectadoException("disconnected");
        when(calendar.createEvent(any())).thenThrow(disconnected, new IOException("io"),
                new GeneralSecurityException("security"));
        assertSame(disconnected, assertThrows(GoogleCalendarDesconectadoException.class,
                () -> service.approve(10, "ok")));
        assertInstanceOf(IOException.class, assertThrows(GoogleCalendarIntegrationException.class,
                () -> service.approve(10, "ok")).getCause());
        assertInstanceOf(GeneralSecurityException.class, assertThrows(GoogleCalendarIntegrationException.class,
                () -> service.approve(10, "ok")).getCause());
        verify(schedules, never()).saveAndFlush(any());
    }

    @Test
    void persistenceFailureCompensatesEventForBothCreationPathsEvenWhenDeletionFails() throws Exception {
        Agendamento appointment = schedule();
        when(schedules.findById(10)).thenReturn(Optional.of(appointment));
        when(schedules.atualizarStatusSeStatusAtualFor(anyInt(), any(), any(), any())).thenReturn(1);
        when(users.findById(2)).thenReturn(Optional.of(new Usuario()));
        when(mapper.toEntity(any())).thenReturn(appointment);
        when(calendar.createEvent(any())).thenReturn(new GoogleCalendarEventoPostResponseDTO("event", "Visita", "link"));
        RuntimeException failure = new RuntimeException("database");
        when(schedules.saveAndFlush(appointment)).thenThrow(failure);
        doThrow(new IOException("delete failed")).doNothing().when(calendar).deleteEvent("event");

        assertSame(failure, assertThrows(RuntimeException.class, () -> service.approve(10, "ok")));
        assertSame(failure, assertThrows(RuntimeException.class,
                () -> service.createAndApproveAsAdmin(2, "Visita", "Descrição", start, end, "ok")));
        verify(calendar, times(2)).deleteEvent("event");
    }

    @Test
    void reconciliationCancelsOnlyApprovedAppointmentsAndAppendsObservation() {
        Agendamento appointment = schedule();
        when(schedules.findByGoogleEventId("event")).thenReturn(Optional.of(appointment));
        var cancelled = new GoogleCalendarEventoAlteradoGetResponseDTO("event", "CANCELLED", null, null);
        service.reconcileWithGoogle(cancelled);
        verify(schedules, never()).save(any());
        appointment.setStatus(StatusAgendamento.APROVADO);
        service.reconcileWithGoogle(cancelled);
        assertEquals(StatusAgendamento.CANCELADO, appointment.getStatus());
        assertEquals("Evento removido diretamente no Google Calendar.", appointment.getObservacaoAdmin());
        appointment.setStatus(StatusAgendamento.APROVADO);
        appointment.setObservacaoAdmin("Existente");
        service.reconcileWithGoogle(cancelled);
        assertEquals("Existente | Evento removido diretamente no Google Calendar.", appointment.getObservacaoAdmin());
        appointment.setStatus(StatusAgendamento.APROVADO);
        appointment.setObservacaoAdmin("  ");
        service.reconcileWithGoogle(cancelled);
        assertEquals("Evento removido diretamente no Google Calendar.", appointment.getObservacaoAdmin());
        verify(schedules, times(3)).save(appointment);
        service.reconcileWithGoogle(new GoogleCalendarEventoAlteradoGetResponseDTO("missing", "cancelled", null, null));
    }

    @Test
    void reconciliationUpdatesOnlyChangedCompleteTimes() {
        Agendamento appointment = schedule();
        appointment.setStatus(StatusAgendamento.APROVADO);
        when(schedules.findByGoogleEventId("event")).thenReturn(Optional.of(appointment));
        service.reconcileWithGoogle(new GoogleCalendarEventoAlteradoGetResponseDTO("event", "confirmed", null, end));
        service.reconcileWithGoogle(new GoogleCalendarEventoAlteradoGetResponseDTO("event", "confirmed", start, null));
        service.reconcileWithGoogle(new GoogleCalendarEventoAlteradoGetResponseDTO("event", "confirmed", start, end));
        verify(schedules, never()).save(any());
        service.reconcileWithGoogle(new GoogleCalendarEventoAlteradoGetResponseDTO("event", "confirmed", start, end.plusHours(1)));
        assertEquals(end.plusHours(1), appointment.getFim());
        LocalDateTime newStart = start.plusDays(1);
        LocalDateTime newEnd = end.plusDays(1);
        service.reconcileWithGoogle(new GoogleCalendarEventoAlteradoGetResponseDTO("event", "confirmed", newStart, newEnd));
        assertEquals(newStart, appointment.getInicio());
        assertEquals(newEnd, appointment.getFim());
        verify(schedules, times(2)).save(appointment);
    }
}
