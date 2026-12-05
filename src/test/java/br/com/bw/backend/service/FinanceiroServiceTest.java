package br.com.bw.backend.service;

import br.com.bw.backend.entity.Financeiro;
import br.com.bw.backend.repository.FinanceiroRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FinanceiroServiceTest {

    @Test
    void findAll_delegates_to_repo() {
        FinanceiroRepository repo = mock(FinanceiroRepository.class);
        when(repo.findAll(any(PageRequest.class))).thenReturn(new PageImpl<>(List.of()));
        FinanceiroService svc = new FinanceiroService(repo);
        assertNotNull(svc.findAll(PageRequest.of(0, 10)));
    }

    @Test
    void findById_throws_when_not_found() {
        FinanceiroRepository repo = mock(FinanceiroRepository.class);
        when(repo.findById(1)).thenReturn(Optional.empty());
        FinanceiroService svc = new FinanceiroService(repo);
        assertThrows(RuntimeException.class, () -> svc.findById(1));
    }

    @Test
    void getKpis_and_monthly_comparison() {
        FinanceiroRepository repo = mock(FinanceiroRepository.class);
        when(repo.sumValorRecebidoFinalByDataPedidoBetween(any(), any())).thenReturn(new BigDecimal("1000"));
        when(repo.sumFreteByDataPedidoBetween(any(), any())).thenReturn(new BigDecimal("200"));

        FinanceiroService svc = new FinanceiroService(repo);
        var kpis = svc.getKpis();
        assertNotNull(kpis);

        when(repo.sumValorRecebidoFinalByDataPedidoBetween(any(), any())).thenReturn(new BigDecimal("10"));
        when(repo.sumFreteByDataPedidoBetween(any(), any())).thenReturn(new BigDecimal("2"));
        var list = svc.getMonthlyComparison(2);
        assertEquals(2, list.size());
    }
}
