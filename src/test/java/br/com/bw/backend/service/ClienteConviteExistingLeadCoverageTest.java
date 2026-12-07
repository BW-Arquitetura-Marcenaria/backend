package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.ClienteConvitePostRequestDTO;
import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.exception.ConflictException;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ClienteConviteExistingLeadCoverageTest {

    @Test
    void rejectsLinkedLeadAndUpdatesAnUnlinkedLeadOnlyWithUsefulProjectData() {
        LeadInstagramRepository leads = mock(LeadInstagramRepository.class);
        UsuarioRepository users = mock(UsuarioRepository.class);
        TokenService tokens = mock(TokenService.class);
        EmailService email = mock(EmailService.class);
        ClienteConviteService service = new ClienteConviteService(leads, users, tokens, email);
        ReflectionTestUtils.setField(service, "baseUrl", "https://app.example");
        when(users.existsByEmail("linked@example.com")).thenReturn(false);
        when(leads.findByEmail("linked@example.com")).thenReturn(Optional.of(linkedLead()));

        assertThrows(ConflictException.class, () -> service.invite(4,
                new ClienteConvitePostRequestDTO("Cliente", "linked@example.com", null, null)));

        LeadInstagram existing = new LeadInstagram();
        existing.setEmail("existing@example.com");
        existing.setMovel("Projeto anterior");
        existing.setOrcamento(new BigDecimal("8000"));
        when(users.existsByEmail("existing@example.com")).thenReturn(false);
        when(leads.findByEmail("existing@example.com")).thenReturn(Optional.of(existing));
        when(tokens.generate()).thenReturn("new-token");
        when(tokens.hash("new-token")).thenReturn("new-hash");

        service.invite(4, new ClienteConvitePostRequestDTO(
                "  Cliente   Existente ", "existing@example.com", " Cozinha ", new BigDecimal("12000")));

        assertEquals("Cliente Existente", existing.getNome());
        assertEquals("Cozinha", existing.getMovel());
        assertEquals(new BigDecimal("12000"), existing.getOrcamento());
        assertEquals("new-hash", existing.getTokenHash());
        verify(email).sendClientInvite(eq("existing@example.com"), eq("Cliente Existente"),
                eq("https://app.example/cadastro?token=new-token"), anyLong());
    }

    @Test
    void ignoresBlankProjectAndNonPositiveBudgetOnAnExistingInvitation() {
        LeadInstagramRepository leads = mock(LeadInstagramRepository.class);
        UsuarioRepository users = mock(UsuarioRepository.class);
        TokenService tokens = mock(TokenService.class);
        ClienteConviteService service = new ClienteConviteService(
                leads, users, tokens, mock(EmailService.class));
        ReflectionTestUtils.setField(service, "baseUrl", "https://app.example");
        LeadInstagram existing = new LeadInstagram();
        existing.setMovel("Manter");
        existing.setOrcamento(new BigDecimal("300"));
        when(leads.findByEmail("keep@example.com")).thenReturn(Optional.of(existing));
        when(tokens.generate()).thenReturn("token");

        service.invite(4, new ClienteConvitePostRequestDTO(
                "Cliente", "keep@example.com", "   ", BigDecimal.ZERO));

        assertEquals("Manter", existing.getMovel());
        assertEquals(new BigDecimal("300"), existing.getOrcamento());
    }

    private static LeadInstagram linkedLead() {
        LeadInstagram lead = new LeadInstagram();
        lead.setUsuario(Usuario.builder().id(8).build());
        return lead;
    }
}
