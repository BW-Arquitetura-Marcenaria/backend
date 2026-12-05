package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.LeadInstagramPostRequestDTO;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LeadInstagramServiceMinimalTest {

    @Test
    void register_throws_when_no_instagram_or_usuario() {
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        TokenService tokenService = mock(TokenService.class);

        LeadInstagramService svc = new LeadInstagramService(leadRepo, userRepo, tokenService);

        LeadInstagramPostRequestDTO dto = new LeadInstagramPostRequestDTO(
                null, // origem
                null, // instagramId
                null, // usuarioId
                null, // crmLeadId
                null, // nome
                null, // saoPaulo
                null, // ambiente
                null, // movel
                null, // cor
                null, // material
                null, // orcamento
                null, // situacaoProjeto
                null, // precisaVisitaTecnica
                null, // resumoConversa
                null, // score
                null  // classificacao
        );
        assertThrows(BusinessValidationException.class, () -> svc.register(dto));
    }
}
