package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.FunilEtapaPutRequestDTO;
import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.EtapaFunil;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FunilDetailsBranchesCoverageTest {

    @Test
    void detailsExposeLeadMetadataAndDefaultMissingStage() {
        LeadInstagramRepository leads = mock(LeadInstagramRepository.class);
        UsuarioRepository users = mock(UsuarioRepository.class);
        FunilService service = new FunilService(leads, users);
        Usuario user = Usuario.builder().id(12).nome("Bia").sobrenome("Santos")
                .etapaFunil(null).perfil(Perfil.CLIENTE).build();
        LeadInstagram lead = new LeadInstagram();
        lead.setOrigem(LeadInstagram.ORIGEM_INSTAGRAM);
        lead.setOrcamento(new BigDecimal("15000"));
        lead.setScore(86);
        lead.setClassificacao("QUENTE");
        when(users.findById(12)).thenReturn(Optional.of(user));
        when(leads.findByUsuarioId(12)).thenReturn(Optional.of(lead));

        var details = service.findDetailsById(12);

        assertEquals(EtapaFunil.NOVO_LEAD, details.etapa());
        assertEquals(new BigDecimal("15000"), details.orcamento());
        assertEquals(86, details.score());
        assertEquals("QUENTE", details.classificacao());
    }

    @Test
    void rejectsAStageOutsideTheBoardAndMissingClient() {
        LeadInstagramRepository leads = mock(LeadInstagramRepository.class);
        UsuarioRepository users = mock(UsuarioRepository.class);
        FunilService service = new FunilService(leads, users);
        assertThrows(br.com.bw.backend.exception.BusinessValidationException.class, () -> service.updateStage(
                1, 99, new FunilEtapaPutRequestDTO(null)));

        when(users.findById(99)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.updateStage(
                1, 99, new FunilEtapaPutRequestDTO(EtapaFunil.FECHADO)));
    }

    @Test
    void rendersTitlesForEveryStageOnAnEmptyBoard() {
        FunilService service = new FunilService(
                mock(LeadInstagramRepository.class), mock(UsuarioRepository.class));

        var columns = service.findAll(null).colunas();

        assertEquals(java.util.List.of("Novo Lead", "Em Qualificação", "Qualificado",
                        "Orçamento Enviado", "Em Negociação", "Fechado"),
                columns.stream().map(column -> column.titulo()).toList());
    }
}
