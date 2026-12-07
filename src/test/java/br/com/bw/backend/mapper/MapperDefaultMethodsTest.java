package br.com.bw.backend.mapper;

import br.com.bw.backend.entity.Financeiro;
import br.com.bw.backend.entity.Projeto;
import br.com.bw.backend.entity.Rastreabilidade;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MapperDefaultMethodsTest {

    @Test
    void pageConvertersHandleEmptyPages() {
        assertEquals(0, new ProjetoMapperImpl()
                .toProjetoGetResponseDTO(Page.<Projeto>empty()).getTotalElements());
        assertEquals(0, new FinanceiroMapperImpl()
                .toFinanceiroGetResponseDTO(Page.<Financeiro>empty()).getTotalElements());
        assertEquals(0, new RastreabilidadeMapperImpl()
                .toRastreabilidadeGetResponseDTO(Page.<Rastreabilidade>empty()).getTotalElements());
    }

    @Test
    void rastreabilidadeDateConversionHandlesNullAndDate() {
        RastreabilidadeMapper mapper = new RastreabilidadeMapperImpl();
        assertNull(mapper.map(null));
        assertEquals(LocalDateTime.of(2025, 3, 4, 0, 0),
                mapper.map(LocalDate.of(2025, 3, 4)));
    }
}
