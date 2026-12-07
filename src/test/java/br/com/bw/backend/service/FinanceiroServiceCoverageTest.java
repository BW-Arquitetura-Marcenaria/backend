package br.com.bw.backend.service;

import br.com.bw.backend.entity.Financeiro;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.repository.FinanceiroRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FinanceiroServiceCoverageTest {

    @Test
    void savesUpdatesAndDeletesFinancialRecords() {
        var repository = mock(FinanceiroRepository.class);
        var service = new FinanceiroService(repository);
        var record = new Financeiro();
        record.setId(5);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        assertSame(record, service.save(record));

        var existing = new Financeiro();
        existing.setId(7);
        when(repository.findById(7)).thenReturn(Optional.of(existing));
        var replacement = new Financeiro();
        replacement.setId(99);
        assertSame(replacement, service.update(7, replacement));
        assertEquals(7, replacement.getId());

        service.delete(7);
        verify(repository).delete(existing);
        when(repository.findById(8)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.update(8, new Financeiro()));
        assertThrows(NotFoundException.class, () -> service.delete(8));
    }

    @Test
    void handlesZeroDenominatorsAndClampsMonthlyRangeToOneMonth() {
        var repository = mock(FinanceiroRepository.class);
        when(repository.sumValorRecebidoFinalByDataPedidoBetween(any(), any()))
                .thenReturn(BigDecimal.ZERO);
        when(repository.sumFreteByDataPedidoBetween(any(), any()))
                .thenReturn(BigDecimal.ZERO);
        var service = new FinanceiroService(repository);

        var kpis = service.getKpis();
        assertEquals(BigDecimal.ZERO, kpis.variacaoReceitasPercentual());
        assertEquals(BigDecimal.ZERO, kpis.variacaoDespesasPercentual());
        assertEquals(BigDecimal.ZERO, kpis.margemPercentual());
        var months = service.getMonthlyComparison(0);
        assertEquals(1, months.size());
        assertEquals(BigDecimal.ZERO.setScale(2), months.get(0).receitas());
        verify(repository, times(3)).sumValorRecebidoFinalByDataPedidoBetween(any(), any());
    }

    @Test
    void monthlyComparisonReturnsChronologicalFormattedMonths() {
        var repository = mock(FinanceiroRepository.class);
        when(repository.sumValorRecebidoFinalByDataPedidoBetween(any(), any()))
                .thenReturn(new BigDecimal("12.345"));
        when(repository.sumFreteByDataPedidoBetween(any(), any()))
                .thenReturn(new BigDecimal("2.345"));
        var months = new FinanceiroService(repository).getMonthlyComparison(2);

        assertEquals(2, months.size());
        assertTrue(months.get(0).mes().compareTo(months.get(1).mes()) < 0);
        assertEquals(new BigDecimal("12.35"), months.get(0).receitas());
        assertEquals(new BigDecimal("2.35"), months.get(0).despesas());
    }
}
