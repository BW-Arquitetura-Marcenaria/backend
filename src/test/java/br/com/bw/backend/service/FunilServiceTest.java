package br.com.bw.backend.service;

import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.EtapaFunil;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.dto.request.FunilEtapaPutRequestDTO;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FunilServiceTest {

    @Test
    void updateStage_rejects_null_stage_without_querying_repository() {
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        FunilService svc = new FunilService(mock(LeadInstagramRepository.class), userRepo);

        assertThrows(BusinessValidationException.class,
                () -> svc.updateStage(1, 2, new FunilEtapaPutRequestDTO(null)));
        verifyNoInteractions(userRepo);
    }

    @Test
    void findAll_throws_on_invalid_origin() {
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        FunilService svc = new FunilService(leadRepo, userRepo);

        assertThrows(RuntimeException.class, () -> svc.findAll("invalid"));
    }

    @Test
    void findDetailsById_throws_when_not_found() {
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        FunilService svc = new FunilService(leadRepo, userRepo);

        when(userRepo.findById(1)).thenReturn(java.util.Optional.empty());
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> svc.findDetailsById(1));
    }

    @Test
    void findAllBuildsColumnsAndAggregatesActiveOpportunities() {
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        FunilService svc = new FunilService(leadRepo, userRepo);
        LocalDateTime received = LocalDateTime.of(2025, 1, 2, 3, 4);

        Usuario newLead = usuario(1, "Ana", "Silva", null, EtapaFunil.NOVO_LEAD, null);
        LeadInstagram instagramLead = lead("Instagram", "Armário", "Cozinha",
                "100.00", 80, received);
        Usuario qualified = usuario(2, "Bia", null, null, EtapaFunil.QUALIFICADO, received);
        Usuario proposal = usuario(3, "", "  ", null, EtapaFunil.ORCAMENTO_ENVIADO, null);
        LeadInstagram platformLead = lead("Plataforma", null, "Sala", null, 70, received);
        Usuario negotiating = usuario(4, "Caio", "Souza", "instagram-4",
                EtapaFunil.EM_NEGOCIACAO, received);
        LeadInstagram inferredInstagramLead = lead(null, " Mesa ", null, null, null, null);
        Usuario closed = usuario(5, "Dora", "Lima", null, EtapaFunil.FECHADO, null);
        LeadInstagram closedLead = lead("Plataforma", null, null, "500.00", 100, received);

        when(leadRepo.findClientesComLead(Perfil.CLIENTE)).thenReturn(List.of(
                new Object[]{newLead, instagramLead},
                new Object[]{qualified, null},
                new Object[]{proposal, platformLead},
                new Object[]{negotiating, inferredInstagramLead},
                new Object[]{closed, closedLead}
        ));

        var result = svc.findAll(null);

        assertEquals(4, result.oportunidadesAtivas());
        assertEquals(new BigDecimal("100.00"), result.pipeline());
        assertEquals(75, result.scoreMedio());
        assertEquals(6, result.colunas().size());
        assertEquals("Ana Silva", result.colunas().get(0).cards().get(0).nome());
        assertEquals("AS", result.colunas().get(0).cards().get(0).iniciais());
        assertEquals("Armário · Cozinha", result.colunas().get(0).cards().get(0).tipoProjeto());
        assertEquals(received, result.colunas().get(0).cards().get(0).recebidoEm());
        assertEquals(0, result.colunas().get(1).total());
        assertEquals("Plataforma", result.colunas().get(3).cards().get(0).origem());
        assertEquals("", result.colunas().get(3).cards().get(0).iniciais());
        assertEquals("Sala", result.colunas().get(3).cards().get(0).tipoProjeto());
        assertEquals("Instagram", result.colunas().get(4).cards().get(0).origem());
        assertEquals("Mesa", result.colunas().get(4).cards().get(0).tipoProjeto());
        assertEquals(1, result.colunas().get(5).total());
    }

    @Test
    void findAllSupportsOriginFiltersAndRejectsUnknownFilters() {
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        FunilService svc = new FunilService(leadRepo, userRepo);
        Usuario instagram = usuario(1, "Ana", "Silva", "ig", EtapaFunil.NOVO_LEAD, null);
        Usuario platform = usuario(2, "Bia", "Lima", null, EtapaFunil.NOVO_LEAD, null);
        when(leadRepo.findClientesComLead(Perfil.CLIENTE)).thenReturn(List.of(
                new Object[]{instagram, null},
                new Object[]{platform, null}
        ));

        assertEquals(1, svc.findAll("iNsTaGrAm").colunas().get(0).total());
        assertEquals(1, svc.findAll("Plataforma").colunas().get(0).total());
        assertEquals(2, svc.findAll("todos").colunas().get(0).total());
        assertThrows(RuntimeException.class, () -> svc.findAll("unknown"));
    }

    @Test
    void findDetailsAndUpdateStageHandleMissingLeadAndInvalidUsers() {
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        FunilService svc = new FunilService(leadRepo, userRepo);
        Usuario user = usuario(1, "Ana", "Silva", null, EtapaFunil.NOVO_LEAD, null);
        when(userRepo.findById(1)).thenReturn(Optional.of(user));
        when(userRepo.findById(2)).thenReturn(Optional.of(
                Usuario.builder().id(2).perfil(Perfil.ADMIN).build()));
        when(leadRepo.findByUsuarioId(1)).thenReturn(Optional.empty());

        var details = svc.findDetailsById(1);
        assertEquals(EtapaFunil.NOVO_LEAD, details.etapa());
        assertEquals("AS", details.iniciais());
        assertNull(details.tipoProjeto());
        assertNull(details.recebidoEm());

        assertThrows(RuntimeException.class,
                () -> svc.updateStage(99, 1, new br.com.bw.backend.dto.request.FunilEtapaPutRequestDTO(null)));
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> svc.findDetailsById(2));

        var updated = svc.updateStage(99, 1,
                new br.com.bw.backend.dto.request.FunilEtapaPutRequestDTO(EtapaFunil.FECHADO));
        assertEquals(EtapaFunil.FECHADO, updated.etapa());
        assertEquals(EtapaFunil.FECHADO, user.getEtapaFunil());
    }

    private static Usuario usuario(
            Integer id, String nome, String sobrenome, String instagramId,
            EtapaFunil etapa, LocalDateTime dataCadastro) {
        return Usuario.builder()
                .id(id)
                .nome(nome)
                .sobrenome(sobrenome)
                .instagramId(instagramId)
                .etapaFunil(etapa)
                .dataCadastro(dataCadastro)
                .perfil(Perfil.CLIENTE)
                .build();
    }

    private static LeadInstagram lead(
            String origem, String movel, String ambiente, String orcamento,
            Integer score, LocalDateTime criadoEm) {
        LeadInstagram lead = new LeadInstagram();
        lead.setOrigem(origem);
        lead.setMovel(movel);
        lead.setAmbiente(ambiente);
        lead.setOrcamento(orcamento == null ? null : new BigDecimal(orcamento));
        lead.setScore(score);
        lead.setCriadoEm(criadoEm);
        return lead;
    }
}
