package br.com.bw.backend.service;

import br.com.bw.backend.repository.EstadoOAuthGoogleRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EstadoOAuthGoogleInvalidStateCoverageTest {

    @Test
    void rejectsBlankInputsAndReportsWhenNoStateWasConsumed() {
        EstadoOAuthGoogleRepository repository = mock(EstadoOAuthGoogleRepository.class);
        EstadoOAuthGoogleService service = new EstadoOAuthGoogleService(repository);

        assertFalse(service.consumeState(null, "browser"));
        assertFalse(service.consumeState("   ", "browser"));
        assertFalse(service.consumeState("state", null));
        assertFalse(service.consumeState("state", "\t"));
        verify(repository, org.mockito.Mockito.never())
                .consumirSeValido(any(), any(), any(), any());

        when(repository.consumirSeValido(any(), any(), any(), any())).thenReturn(0);
        assertFalse(service.consumeState("state", "browser"));
        verify(repository).consumirSeValido(any(), any(), any(), any());
    }
}
