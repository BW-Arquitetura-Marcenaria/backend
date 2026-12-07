package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.ConviteAdminPostRequestDTO;
import br.com.bw.backend.dto.request.ConviteAdminAceitarPostRequestDTO;
import br.com.bw.backend.dto.request.ConviteAdminRecusarPostRequestDTO;
import br.com.bw.backend.entity.ConviteAdmin;
import br.com.bw.backend.entity.Empresa;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.entity.enums.StatusConvite;
import br.com.bw.backend.repository.ConviteAdminRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConviteAdminServiceTest {

    private ConviteAdminRepository conviteRepo;
    private UsuarioRepository usuarioRepo;
    private TokenService tokenService;
    private PasswordEncoder passwordEncoder;
    private EmailService emailService;
    private ConviteAdminService service;
    private Empresa company;
    private Usuario admin;

    @BeforeEach
    void setUp() throws Exception {
        conviteRepo = mock(ConviteAdminRepository.class);
        usuarioRepo = mock(UsuarioRepository.class);
        tokenService = mock(TokenService.class);
        passwordEncoder = mock(PasswordEncoder.class);
        emailService = mock(EmailService.class);
        service = new ConviteAdminService(
                conviteRepo, usuarioRepo, tokenService, passwordEncoder, emailService);

        company = Empresa.builder().id(9).razaoSocial("Empresa Ltda").nomeFantasia("").build();
        admin = Usuario.builder().id(1).nome("Admin").sobrenome("Principal")
                .email("admin@example.com").cpf("11111111111").perfil(Perfil.ADMIN)
                .empresa(company).ativo(true).build();
        when(usuarioRepo.findById(1)).thenReturn(Optional.of(admin));
        when(conviteRepo.findByStatusAndExpiraEmBefore(eq(StatusConvite.PENDENTE), any()))
                .thenReturn(List.of());
        var expiration = ConviteAdminService.class.getDeclaredField("expiracaoHoras");
        expiration.setAccessible(true);
        expiration.setInt(service, 24);
    }

    @Test
    void invite_validates_input_and_uses_repositories() {
        // missing space in name
        var dto = new ConviteAdminPostRequestDTO("SingleName", "e@f.com", "12345678901");
        assertThrows(RuntimeException.class, () -> service.invite(1, dto));
    }

    @Test
    void inviteNormalizesDataClosesExpiredInvitesAndSendsEmail() {
        ConviteAdmin expired = invitation("Old User", "old@example.com", "22222222222",
                LocalDateTime.now().minusHours(1));
        when(conviteRepo.findByStatusAndExpiraEmBefore(eq(StatusConvite.PENDENTE), any()))
                .thenReturn(List.of(expired));
        when(usuarioRepo.existsByEmail(anyString())).thenReturn(false);
        when(usuarioRepo.existsByCpf(anyString())).thenReturn(false);
        when(conviteRepo.existsByEmailAndStatus(anyString(), eq(StatusConvite.PENDENTE))).thenReturn(false);
        when(conviteRepo.existsByCpfAndStatus(anyString(), eq(StatusConvite.PENDENTE))).thenReturn(false);
        when(tokenService.generate()).thenReturn("raw-token");
        when(tokenService.hash("raw-token")).thenReturn("hashed-token");
        when(conviteRepo.save(any(ConviteAdmin.class))).thenAnswer(invocation -> {
            ConviteAdmin saved = invocation.getArgument(0);
            saved.setId(5);
            return saved;
        });

        var item = service.invite(1,
                new ConviteAdminPostRequestDTO("  Ana   Silva ", " ANA@EXAMPLE.COM ", "123.456.789-01"));

        assertEquals(StatusConvite.REVOGADO, expired.getStatus());
        assertEquals("CONVITE", item.tipo());
        assertEquals("Ana Silva", item.nomeCompleto());
        assertEquals("ana@example.com", item.email());
        assertEquals("12345678901", item.cpf());
        verify(tokenService).hash("raw-token");
        verify(emailService).sendAdminInvite(
                eq("ana@example.com"), eq("Ana Silva"), eq("Empresa Ltda"), eq("raw-token"));
    }

    @Test
    void inviteRejectsInvalidCpfAndExistingOrPendingAccounts() {
        assertThrows(RuntimeException.class, () -> service.invite(1,
                new ConviteAdminPostRequestDTO("Ana Silva", "ana@example.com", "123")));

        when(usuarioRepo.existsByEmail("ana@example.com")).thenReturn(true);
        assertThrows(RuntimeException.class, () -> service.invite(1,
                new ConviteAdminPostRequestDTO("Ana Silva", "ana@example.com", "12345678901")));

        when(usuarioRepo.existsByEmail("ana@example.com")).thenReturn(false);
        when(usuarioRepo.existsByCpf("12345678901")).thenReturn(true);
        assertThrows(RuntimeException.class, () -> service.invite(1,
                new ConviteAdminPostRequestDTO("Ana Silva", "ana@example.com", "12345678901")));

        when(usuarioRepo.existsByCpf("12345678901")).thenReturn(false);
        when(conviteRepo.existsByEmailAndStatus("ana@example.com", StatusConvite.PENDENTE))
                .thenReturn(true);
        assertThrows(RuntimeException.class, () -> service.invite(1,
                new ConviteAdminPostRequestDTO("Ana Silva", "ana@example.com", "12345678901")));

        when(conviteRepo.existsByEmailAndStatus("ana@example.com", StatusConvite.PENDENTE))
                .thenReturn(false);
        when(conviteRepo.existsByCpfAndStatus("12345678901", StatusConvite.PENDENTE))
                .thenReturn(true);
        assertThrows(RuntimeException.class, () -> service.invite(1,
                new ConviteAdminPostRequestDTO("Ana Silva", "ana@example.com", "12345678901")));
    }

    @Test
    void listsAdminsAndOnlyUnexpiredPendingInvites() {
        Usuario activeAdmin = Usuario.builder().id(2).nome("Ana").sobrenome(null)
                .email("ana@example.com").cpf("22222222222").ativo(true).build();
        Usuario inactiveAdmin = Usuario.builder().id(3).nome("Bia").sobrenome("Silva")
                .email("bia@example.com").cpf("33333333333").ativo(false).build();
        ConviteAdmin pending = invitation("Caio Lima", "caio@example.com", "44444444444",
                LocalDateTime.now().plusHours(1));
        ConviteAdmin expired = invitation("Dora Lima", "dora@example.com", "55555555555",
                LocalDateTime.now().minusHours(1));
        when(usuarioRepo.findByEmpresaIdAndPerfilOrderByIdAsc(9, Perfil.ADMIN))
                .thenReturn(List.of(activeAdmin, inactiveAdmin));
        when(conviteRepo.findByEmpresaIdAndStatusOrderByCriadoEmDesc(9, StatusConvite.PENDENTE))
                .thenReturn(List.of(pending, expired));

        var result = service.findAll(1);

        assertEquals(1, result.acessosAtivos());
        assertEquals(3, result.administradores().size());
        assertEquals("Ana", result.administradores().get(0).nomeCompleto());
        assertEquals("DESATIVADO", result.administradores().get(1).status());
        assertEquals("CONVITE", result.administradores().get(2).tipo());
    }

    @Test
    void acceptsAndRejectsValidInvitesAndRejectsInvalidTokens() {
        ConviteAdmin invite = invitation("Ana Silva", "ana@example.com", "12345678901",
                LocalDateTime.now().plusHours(1));
        when(tokenService.hash("token")).thenReturn("hashed");
        when(conviteRepo.findByTokenHash("hashed")).thenReturn(Optional.of(invite));
        when(usuarioRepo.existsByEmail(anyString())).thenReturn(false);
        when(usuarioRepo.existsByCpf(anyString())).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(usuarioRepo.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario created = invocation.getArgument(0);
            created.setId(8);
            return created;
        });

        service.accept(new ConviteAdminAceitarPostRequestDTO("token", "password", "password"));
        assertEquals(StatusConvite.ACEITO, invite.getStatus());
        assertEquals(8, invite.getUsuarioId());
        verify(passwordEncoder).encode("password");

        ConviteAdmin rejected = invitation("Bia Silva", "bia@example.com", "22222222222",
                LocalDateTime.now().plusHours(1));
        when(conviteRepo.findByTokenHash("other-hash")).thenReturn(Optional.of(rejected));
        when(tokenService.hash("other")).thenReturn("other-hash");
        service.reject(new ConviteAdminRecusarPostRequestDTO("other"));
        assertEquals(StatusConvite.RECUSADO, rejected.getStatus());

        assertThrows(RuntimeException.class, () -> service.accept(
                new ConviteAdminAceitarPostRequestDTO("token", "one", "two")));
        when(conviteRepo.findByTokenHash("missing-hash")).thenReturn(Optional.empty());
        when(tokenService.hash("missing")).thenReturn("missing-hash");
        assertThrows(RuntimeException.class,
                () -> service.reject(new ConviteAdminRecusarPostRequestDTO("missing")));
    }

    @Test
    void deactivatesOnlyOtherAdministratorsWhenAnotherActiveAdminRemains() {
        Usuario target = Usuario.builder().id(2).nome("Ana").perfil(Perfil.ADMIN)
                .empresa(company).ativo(true).build();
        when(usuarioRepo.findById(2)).thenReturn(Optional.of(target));
        when(usuarioRepo.findByEmpresaIdAndPerfilOrderByIdAsc(9, Perfil.ADMIN))
                .thenReturn(List.of(admin, target));

        service.deactivate(1, 2);
        assertFalse(target.getAtivo());

        assertThrows(RuntimeException.class, () -> service.deactivate(1, 1));

        Usuario onlyOtherAdmin = Usuario.builder().id(3).nome("Bia").perfil(Perfil.ADMIN)
                .empresa(company).ativo(true).build();
        when(usuarioRepo.findById(3)).thenReturn(Optional.of(onlyOtherAdmin));
        when(usuarioRepo.findByEmpresaIdAndPerfilOrderByIdAsc(9, Perfil.ADMIN))
                .thenReturn(List.of(onlyOtherAdmin));
        assertThrows(RuntimeException.class, () -> service.deactivate(1, 3));

        when(usuarioRepo.findById(4)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.deactivate(1, 4));
    }

    private static ConviteAdmin invitation(
            String name, String email, String cpf, LocalDateTime expiresAt) {
        return ConviteAdmin.builder().id(4).empresa(Empresa.builder().id(9)
                .razaoSocial("Empresa Ltda").build()).nomeCompleto(name).email(email)
                .cpf(cpf).tokenHash("hash").status(StatusConvite.PENDENTE)
                .expiraEm(expiresAt).build();
    }
}
