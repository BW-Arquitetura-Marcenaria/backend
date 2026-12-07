package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.CadastroDiretoPostRequestDTO;
import br.com.bw.backend.dto.request.CadastroPostRequestDTO;
import br.com.bw.backend.entity.Empresa;
import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.EtapaFunil;
import br.com.bw.backend.entity.enums.TipoCliente;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.exception.ConflictException;
import br.com.bw.backend.mapper.CadastroMapper;
import br.com.bw.backend.repository.ChatbotLogRepository;
import br.com.bw.backend.repository.EmpresaRepository;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CadastroServiceTest {

    private LeadInstagramRepository leadRepository;
    private UsuarioRepository usuarioRepository;
    private EmpresaRepository empresaRepository;
    private ChatbotLogRepository chatbotLogRepository;
    private TokenService tokenService;
    private PasswordEncoder passwordEncoder;
    private CadastroMapper mapper;
    private CadastroService service;

    @BeforeEach
    void setUp() {
        leadRepository = mock(LeadInstagramRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        empresaRepository = mock(EmpresaRepository.class);
        chatbotLogRepository = mock(ChatbotLogRepository.class);
        tokenService = mock(TokenService.class);
        passwordEncoder = mock(PasswordEncoder.class);
        mapper = mock(CadastroMapper.class);
        service = new CadastroService(leadRepository, usuarioRepository, empresaRepository,
                chatbotLogRepository, tokenService, passwordEncoder, mapper);
        when(tokenService.hash(anyString())).thenReturn("hashed-token");
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(false);
        when(mapper.toEntity(any(CadastroPostRequestDTO.class)))
                .thenReturn(Usuario.builder().build());
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(empresaRepository.save(any(Empresa.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void validateReturnsMappedLeadAndRejectsMissingOrExpiredLinks() {
        LeadInstagram lead = validLead("instagram-user", "user@example.com", true);
        when(leadRepository.findByTokenHash("hashed-token")).thenReturn(Optional.of(lead));

        service.validate("token");
        verify(mapper).toValidateResponse(lead);

        when(leadRepository.findByTokenHash("hashed-token")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.validate("token"));
        LeadInstagram expired = validLead("ig", null, false);
        expired.setTokenExpiraEm(LocalDateTime.now().minusHours(1));
        when(leadRepository.findByTokenHash("hashed-token")).thenReturn(Optional.of(expired));
        assertThrows(RuntimeException.class, () -> service.validate("token"));
    }

    @Test
    void registrationLinksInstagramLeadAndUsesItsQualificationState() {
        LeadInstagram lead = validLead("instagram-user", "person@example.com", true);
        when(leadRepository.findByTokenHash("hashed-token")).thenReturn(Optional.of(lead));
        when(leadRepository.findByEmail("person@example.com")).thenReturn(Optional.empty());
        when(usuarioRepository.existsByInstagramId("instagram-user")).thenReturn(false);
        when(mapper.toEntity(any(CadastroPostRequestDTO.class)))
                .thenReturn(Usuario.builder().build());

        service.register(request("token", TipoCliente.PESSOA_FISICA,
                " PERSON@EXAMPLE.COM ", null, null));

        assertEquals("person@example.com", lead.getEmail());
        assertEquals(EtapaFunil.QUALIFICADO, lead.getUsuario().getEtapaFunil());
        assertEquals("instagram-user", lead.getUsuario().getInstagramId());
        verify(chatbotLogRepository).vincularUsuario("instagram-user", lead.getUsuario());
        verify(leadRepository).save(lead);
        verify(passwordEncoder).encode("password");
    }

    @Test
    void registrationValidatesEmailDuplicatesAndUsedInstagramAccounts() {
        LeadInstagram lead = validLead("instagram-user", "expected@example.com", false);
        when(leadRepository.findByTokenHash("hashed-token")).thenReturn(Optional.of(lead));
        assertThrows(BusinessValidationException.class, () -> service.register(request(
                "token", TipoCliente.PESSOA_FISICA, "different@example.com", null, null)));

        LeadInstagram otherLead = new LeadInstagram();
        otherLead.setId(20);
        when(leadRepository.findByEmail("expected@example.com")).thenReturn(Optional.of(otherLead));
        assertThrows(ConflictException.class, () -> service.register(request(
                "token", TipoCliente.PESSOA_FISICA, "expected@example.com", null, null)));

        when(leadRepository.findByEmail("expected@example.com")).thenReturn(Optional.empty());
        when(usuarioRepository.existsByInstagramId("instagram-user")).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.register(request(
                "token", TipoCliente.PESSOA_FISICA, "expected@example.com", null, null)));
    }

    @Test
    void directRegistrationCreatesNewLeadAndLinksUnusedInvitationWhenPresent() {
        when(leadRepository.findByEmail("direct@example.com")).thenReturn(Optional.empty());
        service.registerDirect(directRequest(TipoCliente.PESSOA_FISICA, " DIRECT@EXAMPLE.COM ", null, null));
        verify(mapper).toEntity(any(CadastroPostRequestDTO.class));
        verify(leadRepository, never()).save(any(LeadInstagram.class));

        LeadInstagram invitation = validLead(null, "direct@example.com", false);
        when(leadRepository.findByEmail("direct@example.com")).thenReturn(Optional.of(invitation));
        service.registerDirect(directRequest(TipoCliente.PESSOA_FISICA, "direct@example.com", null, null));
        assertEquals(EtapaFunil.NOVO_LEAD, invitation.getUsuario().getEtapaFunil());
        verify(leadRepository).save(invitation);
    }

    @Test
    void directBusinessRegistrationValidatesAndCreatesCompany() {
        when(empresaRepository.existsByCnpj(anyString())).thenReturn(false);
        service.registerDirect(directRequest(TipoCliente.PESSOA_JURIDICA, "company@example.com",
                "12.345.678/0001-90", "  Empresa Exemplo "));

        verify(empresaRepository).save(any(Empresa.class));
        assertThrows(BusinessValidationException.class, () -> service.registerDirect(
                directRequest(TipoCliente.PESSOA_JURIDICA, "missing@example.com", null, "Empresa")));
        assertThrows(BusinessValidationException.class, () -> service.registerDirect(
                directRequest(TipoCliente.PESSOA_JURIDICA, "missing-name@example.com",
                        "12345678000190", "  ")));

        when(empresaRepository.existsByCnpj("12345678000190")).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.registerDirect(
                directRequest(TipoCliente.PESSOA_JURIDICA, "duplicate@example.com",
                        "12.345.678/0001-90", "Empresa")));
        when(usuarioRepository.existsByEmail("used@example.com")).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.registerDirect(
                directRequest(TipoCliente.PESSOA_FISICA, "used@example.com", null, null)));
    }

    private LeadInstagram validLead(String instagramId, String email, boolean saoPaulo) {
        LeadInstagram lead = new LeadInstagram();
        lead.setId(1);
        lead.setInstagramId(instagramId);
        lead.setEmail(email);
        lead.setSaoPaulo(saoPaulo);
        lead.setTokenExpiraEm(LocalDateTime.now().plusHours(1));
        return lead;
    }

    private static CadastroPostRequestDTO request(
            String token, TipoCliente tipo, String email, String cnpj, String razaoSocial) {
        return new CadastroPostRequestDTO(token, tipo, "Ana", "Silva", "123.456.789-01",
                LocalDate.of(1990, 1, 1), email, "11999999999", "Instagram",
                "password", cnpj, razaoSocial, null);
    }

    private static CadastroDiretoPostRequestDTO directRequest(
            TipoCliente tipo, String email, String cnpj, String razaoSocial) {
        return new CadastroDiretoPostRequestDTO(tipo, "Ana", "Silva", "123.456.789-01",
                LocalDate.of(1990, 1, 1), email, "11999999999", "Plataforma",
                "password", cnpj, razaoSocial, null);
    }
}
