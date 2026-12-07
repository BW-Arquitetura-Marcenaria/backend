package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.LeadInstagramPostRequestDTO;
import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.EtapaFunil;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LeadInstagramCoverageTest {
    private final LeadInstagramRepository leads = mock(LeadInstagramRepository.class);
    private final UsuarioRepository users = mock(UsuarioRepository.class);
    private final TokenService tokens = mock(TokenService.class);
    private final LeadInstagramService service = new LeadInstagramService(leads, users, tokens);

    private LeadInstagramPostRequestDTO request(String instagram, Integer user) {
        return new LeadInstagramPostRequestDTO(null, instagram, user, "crm", "Nome", true,
                "Sala", "Mesa", "Azul", "Madeira", BigDecimal.TEN, "Novo", true,
                "Resumo", 50, " quente ");
    }

    @Test
    void createsAndReusesPlatformLead() {
        assertThrows(BusinessValidationException.class, () -> service.register(request(null, 1)));
        Usuario user = new Usuario();
        user.setId(1);
        user.setEmail("user@example.com");
        when(users.findById(1)).thenReturn(Optional.of(user));
        service.register(request(null, 1));
        var lead = org.mockito.ArgumentCaptor.forClass(LeadInstagram.class);
        verify(leads).save(lead.capture());
        assertEquals(LeadInstagram.ORIGEM_PLATAFORMA, lead.getValue().getOrigem());
        assertEquals("quente", lead.getValue().getClassificacao());
        assertEquals(EtapaFunil.QUALIFICADO, user.getEtapaFunil());
        when(leads.findByUsuarioId(1)).thenReturn(Optional.of(lead.getValue()));
        service.register(request(null, 1));
        verify(leads, times(2)).save(lead.getValue());
    }

    @Test
    void createsAndReusesInstagramToken() {
        ReflectionTestUtils.setField(service, "baseUrl", "https://example.test");
        ReflectionTestUtils.setField(service, "validadeHoras", 48L);
        when(users.existsByInstagramId("existing")).thenReturn(true);
        assertTrue(service.register(request("existing", null)).jaCadastrado());
        when(tokens.generate()).thenReturn("token");
        when(tokens.hash("token")).thenReturn("hash");
        var result = service.register(request("insta", null));
        assertEquals("https://example.test/cadastro?token=token", result.link());
        var lead = org.mockito.ArgumentCaptor.forClass(LeadInstagram.class);
        verify(leads).save(lead.capture());
        assertEquals("hash", lead.getValue().getTokenHash());
        lead.getValue().setTokenExpiraEm(LocalDateTime.now().plusHours(1));
        when(leads.findByInstagramId("insta")).thenReturn(Optional.of(lead.getValue()));
        assertTrue(service.register(request("insta", null)).linkJaEnviado());
        verify(tokens, times(1)).generate();
    }
}
