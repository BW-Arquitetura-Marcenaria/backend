package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.CadastroDiretoPostRequestDTO;
import br.com.bw.backend.dto.request.CadastroPostRequestDTO;
import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.entity.Empresa;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.EtapaFunil;
import br.com.bw.backend.entity.enums.TipoCliente;
import br.com.bw.backend.mapper.CadastroMapper;
import br.com.bw.backend.repository.ChatbotLogRepository;
import br.com.bw.backend.repository.EmpresaRepository;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CadastroServiceRemainingCoverageTest {

    @Test
    void registrationAcceptsItsOwnLeadAndKeepsInvitationOutOfInstagramFlow() {
        LeadInstagramRepository leads = mock(LeadInstagramRepository.class);
        UsuarioRepository users = mock(UsuarioRepository.class);
        EmpresaRepository companies = mock(EmpresaRepository.class);
        ChatbotLogRepository chatbotLogs = mock(ChatbotLogRepository.class);
        TokenService tokens = mock(TokenService.class);
        PasswordEncoder passwords = mock(PasswordEncoder.class);
        CadastroMapper mapper = mock(CadastroMapper.class);
        CadastroService service = new CadastroService(
                leads, users, companies, chatbotLogs, tokens, passwords, mapper);

        LeadInstagram invitation = validInvitation(null, "invite@example.com");
        when(tokens.hash("token")).thenReturn("hash");
        when(leads.findByTokenHash("hash")).thenReturn(Optional.of(invitation));
        when(leads.findByEmail("invite@example.com")).thenReturn(Optional.of(invitation));
        when(users.existsByEmail(anyString())).thenReturn(false);
        when(users.save(any(Usuario.class))).thenAnswer(call -> call.getArgument(0));
        when(mapper.toEntity(any(CadastroPostRequestDTO.class))).thenReturn(Usuario.builder().build());
        when(passwords.encode(anyString())).thenReturn("encoded");

        service.register(new CadastroPostRequestDTO("token", TipoCliente.PESSOA_FISICA,
                "Ana", "Silva", "123.456.789-01", LocalDate.of(1990, 1, 1),
                " INVITE@EXAMPLE.COM ", "11999999999", "Plataforma", "password",
                null, null, null));

        assertEquals(EtapaFunil.NOVO_LEAD, invitation.getUsuario().getEtapaFunil());
        assertEquals("invite@example.com", invitation.getEmail());
        assertEquals(null, invitation.getUsuario().getInstagramId());
        verify(chatbotLogs, never()).vincularUsuario(anyString(), any());
        verify(leads).save(invitation);
    }

    @Test
    void registrationUsesQualificationStageOutsideSaoPaulo() {
        LeadInstagramRepository leads = mock(LeadInstagramRepository.class);
        UsuarioRepository users = mock(UsuarioRepository.class);
        CadastroMapper mapper = mock(CadastroMapper.class);
        PasswordEncoder passwords = mock(PasswordEncoder.class);
        TokenService tokens = mock(TokenService.class);
        CadastroService service = new CadastroService(
                leads, users, mock(EmpresaRepository.class), mock(ChatbotLogRepository.class),
                tokens, passwords, mapper);
        LeadInstagram lead = validInvitation("instagram-8", "lead@example.com");
        lead.setSaoPaulo(false);
        when(tokens.hash("state")).thenReturn("hashed");
        when(leads.findByTokenHash("hashed")).thenReturn(Optional.of(lead));
        when(leads.findByEmail("lead@example.com")).thenReturn(Optional.empty());
        when(users.existsByEmail(anyString())).thenReturn(false);
        when(users.existsByInstagramId("instagram-8")).thenReturn(false);
        when(users.save(any(Usuario.class))).thenAnswer(call -> call.getArgument(0));
        when(mapper.toEntity(any(CadastroPostRequestDTO.class))).thenReturn(Usuario.builder().build());
        when(passwords.encode(anyString())).thenReturn("encoded");

        service.register(new CadastroPostRequestDTO("state", TipoCliente.PESSOA_FISICA,
                "Caio", "Lima", "123.456.789-01", LocalDate.of(1990, 1, 1),
                "lead@example.com", "11999999999", "Instagram", "password",
                null, null, null));

        assertEquals(EtapaFunil.EM_QUALIFICACAO, lead.getUsuario().getEtapaFunil());
    }

    @Test
    void directRegistrationDoesNotRelinkAnAlreadyLinkedInvitation() {
        LeadInstagramRepository leads = mock(LeadInstagramRepository.class);
        UsuarioRepository users = mock(UsuarioRepository.class);
        CadastroMapper mapper = mock(CadastroMapper.class);
        PasswordEncoder passwords = mock(PasswordEncoder.class);
        CadastroService service = new CadastroService(
                leads, users, mock(EmpresaRepository.class), mock(ChatbotLogRepository.class),
                mock(TokenService.class), passwords, mapper);
        LeadInstagram linked = validInvitation(null, "direct@example.com");
        linked.setUsuario(Usuario.builder().id(5).build());
        when(leads.findByEmail("direct@example.com")).thenReturn(Optional.of(linked));
        when(users.existsByEmail(anyString())).thenReturn(false);
        when(users.save(any(Usuario.class))).thenAnswer(call -> call.getArgument(0));
        when(mapper.toEntity(any(CadastroPostRequestDTO.class))).thenReturn(Usuario.builder().build());
        when(passwords.encode(anyString())).thenReturn("encoded");

        service.registerDirect(new CadastroDiretoPostRequestDTO(TipoCliente.PESSOA_FISICA,
                "Ana", "Silva", "123.456.789-01", LocalDate.of(1990, 1, 1),
                "direct@example.com", "11999999999", "Plataforma", "password",
                null, null, null));

        verify(leads, never()).save(linked);
        assertEquals(5, linked.getUsuario().getId());
    }

    @Test
    void directBusinessRegistrationTrimsProvidedTradeName() {
        EmpresaRepository companies = mock(EmpresaRepository.class);
        UsuarioRepository users = mock(UsuarioRepository.class);
        CadastroMapper mapper = mock(CadastroMapper.class);
        PasswordEncoder passwords = mock(PasswordEncoder.class);
        when(companies.existsByCnpj(anyString())).thenReturn(false);
        when(companies.save(any(Empresa.class))).thenAnswer(call -> call.getArgument(0));
        when(users.existsByEmail(anyString())).thenReturn(false);
        when(users.save(any(Usuario.class))).thenAnswer(call -> call.getArgument(0));
        when(mapper.toEntity(any(CadastroPostRequestDTO.class))).thenReturn(Usuario.builder().build());
        when(passwords.encode(anyString())).thenReturn("encoded");
        CadastroService service = new CadastroService(mock(LeadInstagramRepository.class), users,
                companies, mock(ChatbotLogRepository.class), mock(TokenService.class), passwords, mapper);

        service.registerDirect(new CadastroDiretoPostRequestDTO(TipoCliente.PESSOA_JURIDICA,
                "Joana", "Santos", "123.456.789-01", LocalDate.of(1988, 3, 2),
                "company@example.com", "11999999999", "Plataforma", "password",
                "12.345.678/0001-90", " Oficina Central ", "  Central Móveis  "));

        org.mockito.ArgumentCaptor<Empresa> captured = org.mockito.ArgumentCaptor.forClass(Empresa.class);
        verify(companies).save(captured.capture());
        assertEquals("Central Móveis", captured.getValue().getNomeFantasia());
    }

    private static LeadInstagram validInvitation(String instagramId, String email) {
        LeadInstagram lead = new LeadInstagram();
        lead.setId(7);
        lead.setInstagramId(instagramId);
        lead.setEmail(email);
        lead.setTokenExpiraEm(LocalDateTime.now().plusHours(1));
        return lead;
    }

}
