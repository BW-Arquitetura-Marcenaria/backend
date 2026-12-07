package br.com.bw.backend.controller;

import br.com.bw.backend.dto.request.FunilEtapaPutRequestDTO;
import br.com.bw.backend.dto.request.MinhaContaPutRequestDTO;
import br.com.bw.backend.dto.response.FunilDetalheGetResponseDTO;
import br.com.bw.backend.dto.response.MinhaContaGetResponseDTO;
import br.com.bw.backend.service.FunilService;
import br.com.bw.backend.service.MinhaContaService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountAndFunilDelegationTest {
    @Test
    void forwardsAccountUpdateAndReturnsItsResponse() {
        MinhaContaService service = mock(MinhaContaService.class);
        MinhaContaPutRequestDTO request = mock(MinhaContaPutRequestDTO.class);
        MinhaContaGetResponseDTO expected = mock(MinhaContaGetResponseDTO.class);
        when(service.update(request)).thenReturn(expected);

        var response = new MinhaContaController(service).update(request);

        assertEquals(200, response.getStatusCode().value());
        assertSame(expected, response.getBody());
        verify(service).update(request);
    }

    @Test
    void forwardsFunnelDetailsAndStageUpdate() {
        FunilService service = mock(FunilService.class);
        FunilEtapaPutRequestDTO request = mock(FunilEtapaPutRequestDTO.class);
        FunilDetalheGetResponseDTO expected = mock(FunilDetalheGetResponseDTO.class);
        when(service.findDetailsById(12)).thenReturn(expected);
        when(service.updateStage(7, 12, request)).thenReturn(expected);
        FunilController controller = new FunilController(service);

        assertSame(expected, controller.findDetailsById(12));
        assertSame(expected, controller.updateStage(7, 12, request));
        verify(service).findDetailsById(12);
        verify(service).updateStage(7, 12, request);
    }
}
