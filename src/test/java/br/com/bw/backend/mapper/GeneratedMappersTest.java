package br.com.bw.backend.mapper;

import br.com.bw.backend.dto.request.*;
import br.com.bw.backend.entity.*;
import br.com.bw.backend.entity.enums.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class GeneratedMappersTest {
    @Test
    void financeiroMapsBothRequestsAndResponse() {
        var mapper = new FinanceiroMapperImpl();
        var amount = new BigDecimal("12.34");
        var day = LocalDate.of(2025, 1, 2);
        var post = new FinanceiroPostRequestDTO("mesa", 2, amount, amount, amount, amount,
                amount, amount, amount, amount, day, day, "cliente", "sul");
        var put = new FinanceiroPutRequestDTO(9, "mesa", 2, amount, amount, amount, amount,
                amount, amount, amount, amount, day, day, "cliente", "sul");
        assertNull(mapper.toFinanceiro((FinanceiroPostRequestDTO) null));
        assertNull(mapper.toFinanceiro((FinanceiroPutRequestDTO) null));
        assertNull(mapper.toFinanceiroGetResponseDTO((Financeiro) null));
        var a = mapper.toFinanceiro(post);
        var b = mapper.toFinanceiro(put);
        assertNull(a.getId());
        assertNull(b.getId());
        var response = mapper.toFinanceiroGetResponseDTO(a);
        assertEquals("mesa", response.descricao());
        assertEquals(2, response.quantidade());
        assertEquals(amount, response.valorTotalLiquido());
        assertEquals(day, response.dataEntrega());
        assertEquals("sul", response.regiaoVenda());
        assertEquals(response, mapper.toFinanceiroGetResponseDTO(b));
    }

    @Test
    void projetoMapsClientAndIgnoresRequestIds() {
        var mapper = new ProjetoMapperImpl();
        var post = new ProjetoPostRequestDTO(7, "projeto", BigDecimal.TEN, null);
        var put = new ProjetoPutRequestDTO(8, "projeto", BigDecimal.TEN, null);
        assertNull(mapper.toProjeto((ProjetoPostRequestDTO) null));
        assertNull(mapper.toProjeto((ProjetoPutRequestDTO) null));
        assertNull(mapper.toProjetoGetResponseDTO((Projeto) null));
        var p = mapper.toProjeto(post);
        assertNull(p.getId());
        assertNull(p.getCliente());
        assertNull(mapper.toProjetoGetResponseDTO(p).clienteId());
        p.setCliente(Usuario.builder().id(7).build());
        assertEquals(7, mapper.toProjetoGetResponseDTO(p).clienteId());
        assertEquals("projeto", mapper.toProjeto(put).getTituloProjeto());
        assertNull(mapper.toProjeto(put).getId());
    }

    @Test
    void rastreabilidadeMapsNestedProjectAndDate() {
        var mapper = new RastreabilidadeMapperImpl();
        ReflectionTestUtils.setField(mapper, "projetoMapper", new ProjetoMapperImpl());
        var date = LocalDate.of(2025, 3, 4);
        var post = new RastreabilidadePostRequestDTO("lote", "madeira", "fornecedor", "origem", "cert", "volume", date, 5);
        var put = new RastreabilidadePutRequestDTO("lote", "madeira", "fornecedor", "origem", "cert", "volume", date, 5);
        assertNull(mapper.toRastreabilidade((RastreabilidadePostRequestDTO) null));
        assertNull(mapper.toRastreabilidade((RastreabilidadePutRequestDTO) null));
        assertNull(mapper.toRastreabilidadeGetResponseDTO((Rastreabilidade) null));
        assertNull(mapper.rastreabilidadePostRequestDTOToProjeto(null));
        assertNull(mapper.rastreabilidadePutRequestDTOToProjeto(null));
        var a = mapper.toRastreabilidade(post);
        var b = mapper.toRastreabilidade(put);
        assertEquals(5, a.getProjeto().getId());
        assertEquals(date.atStartOfDay(), a.getDataRegistro());
        var response = mapper.toRastreabilidadeGetResponseDTO(a);
        assertEquals("lote", response.lote());
        assertEquals(5, response.projeto().id());
        assertEquals(response, mapper.toRastreabilidadeGetResponseDTO(b));
    }

    @Test
    void referenciaMapsRequestsAndResponse() {
        var mapper = new ReferenciaMapperImpl();
        var category = CategoriaReferencia.values()[0];
        var unit = UnidadeReferencia.values()[0];
        var date = LocalDateTime.of(2025, 2, 3, 4, 5);
        var post = new ReferenciaPostRequestDTO(category, BigDecimal.TEN, "mesa", "madeira", unit);
        var put = new ReferenciaPutRequestDTO(category, BigDecimal.TEN, "mesa", "madeira", unit, date);
        assertNull(mapper.toReferencia((ReferenciaPostRequestDTO) null));
        assertNull(mapper.toReferencia((ReferenciaPutRequestDTO) null));
        assertNull(mapper.toReferenciaGetResponseDTO(null));
        var a = mapper.toReferencia(post);
        var b = mapper.toReferencia(put);
        assertNull(a.getId());
        assertNull(a.getDataAtualizacao());
        var response = mapper.toReferenciaGetResponseDTO(b);
        assertEquals(category, response.categoria());
        assertEquals(BigDecimal.TEN, response.precoReferencia());
        assertEquals("madeira", response.materialBase());
        assertEquals(unit, response.unidade());
        assertEquals(date, response.dataAtualizacao());
    }
}
