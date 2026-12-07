package br.com.bw.backend.service;

import br.com.bw.backend.entity.ConviteAdmin;
import br.com.bw.backend.entity.Empresa;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.entity.enums.StatusConvite;
import br.com.bw.backend.dto.request.ConviteAdminAceitarPostRequestDTO;
import br.com.bw.backend.repository.ConviteAdminRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConviteAdminServiceCoverageTest {

    @Test
    void validatesPendingInviteAndRejectsExpiredOrAlreadyAnsweredInvites() {
        var invites = mock(ConviteAdminRepository.class);
        var tokens = mock(TokenService.class);
        var company = Empresa.builder().razaoSocial("Empresa Legal").build();
        var invite = ConviteAdmin.builder().nomeCompleto("Ana Silva").email("ana@example.com")
                .empresa(company).status(StatusConvite.PENDENTE)
                .expiraEm(LocalDateTime.now().plusHours(1)).build();
        when(tokens.hash("good-token")).thenReturn("good-hash");
        when(tokens.hash("expired-token")).thenReturn("expired-hash");
        when(tokens.hash("answered-token")).thenReturn("answered-hash");
        when(invites.findByTokenHash("good-hash")).thenReturn(Optional.of(invite));
        when(invites.findByTokenHash("expired-hash")).thenReturn(Optional.of(ConviteAdmin.builder()
                .status(StatusConvite.PENDENTE).expiraEm(LocalDateTime.now().minusMinutes(1)).build()));
        when(invites.findByTokenHash("answered-hash")).thenReturn(Optional.of(ConviteAdmin.builder()
                .status(StatusConvite.RECUSADO).expiraEm(LocalDateTime.now().plusHours(1)).build()));
        var service = new ConviteAdminService(invites, mock(UsuarioRepository.class), tokens,
                mock(PasswordEncoder.class), mock(EmailService.class));

        var result = service.validate("good-token");
        assertEquals("Empresa Legal", result.nomeEmpresa());
        assertEquals("Ana Silva", result.nomeCompleto());
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> service.validate("expired-token"))
                        .getStatusCode());
        assertThrows(ResponseStatusException.class, () -> service.validate("answered-token"));
        when(invites.findByTokenHash("missing-hash")).thenReturn(Optional.empty());
        when(tokens.hash("missing-token")).thenReturn("missing-hash");
        assertThrows(ResponseStatusException.class, () -> service.validate("missing-token"));
    }

    @Test
    void blocksOperationsForNonAdminOrAdminWithoutCompany() {
        var users = mock(UsuarioRepository.class);
        var service = new ConviteAdminService(mock(ConviteAdminRepository.class), users,
                mock(TokenService.class), mock(PasswordEncoder.class), mock(EmailService.class));
        when(users.findById(2)).thenReturn(Optional.of(Usuario.builder().id(2).perfil(Perfil.CLIENTE).build()));
        when(users.findById(3)).thenReturn(Optional.of(Usuario.builder().id(3).perfil(Perfil.ADMIN).build()));

        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> service.findAll(2)).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> service.findAll(3)).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> service.findAll(4)).getStatusCode());
    }

    @Test
    void refusesDeactivationOfAnAdministratorOutsideTheCompany() {
        var users = mock(UsuarioRepository.class);
        var company = Empresa.builder().id(10).build();
        var admin = Usuario.builder().id(1).perfil(Perfil.ADMIN).empresa(company).build();
        var outside = Usuario.builder().id(2).perfil(Perfil.ADMIN)
                .empresa(Empresa.builder().id(11).build()).ativo(true).build();
        when(users.findById(1)).thenReturn(Optional.of(admin));
        when(users.findById(2)).thenReturn(Optional.of(outside));
        var service = new ConviteAdminService(mock(ConviteAdminRepository.class), users,
                mock(TokenService.class), mock(PasswordEncoder.class), mock(EmailService.class));

        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> service.deactivate(1, 2)).getStatusCode());
        assertTrue(outside.getAtivo());

        var noCompany = Usuario.builder().id(3).perfil(Perfil.ADMIN).ativo(true).build();
        var client = Usuario.builder().id(4).perfil(Perfil.CLIENTE).empresa(company).ativo(true).build();
        when(users.findById(3)).thenReturn(Optional.of(noCompany));
        when(users.findById(4)).thenReturn(Optional.of(client));
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> service.deactivate(1, 3)).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> service.deactivate(1, 4)).getStatusCode());
    }

    @Test
    void acceptanceRejectsExistingEmailAndCpfAndInviteNormalizesNullCpf() {
        var invites = mock(ConviteAdminRepository.class);
        var users = mock(UsuarioRepository.class);
        var tokens = mock(TokenService.class);
        var invite = ConviteAdmin.builder().nomeCompleto("Ana Silva").email("ana@example.com")
                .cpf("12345678901").empresa(Empresa.builder().id(10).build())
                .status(StatusConvite.PENDENTE).expiraEm(LocalDateTime.now().plusHours(1)).build();
        when(tokens.hash("token")).thenReturn("hash");
        when(invites.findByTokenHash("hash")).thenReturn(Optional.of(invite));
        var service = new ConviteAdminService(invites, users, tokens, mock(PasswordEncoder.class),
                mock(EmailService.class));

        when(users.existsByEmail("ana@example.com")).thenReturn(true);
        assertThrows(RuntimeException.class, () -> service.accept(
                new ConviteAdminAceitarPostRequestDTO("token", "secret", "secret")));
        when(users.existsByEmail("ana@example.com")).thenReturn(false);
        when(users.existsByCpf("12345678901")).thenReturn(true);
        assertThrows(RuntimeException.class, () -> service.accept(
                new ConviteAdminAceitarPostRequestDTO("token", "secret", "secret")));

        var admin = Usuario.builder().id(1).perfil(Perfil.ADMIN)
                .empresa(Empresa.builder().id(10).razaoSocial("Empresa").build()).build();
        when(users.findById(1)).thenReturn(Optional.of(admin));
        when(invites.findByStatusAndExpiraEmBefore(eq(StatusConvite.PENDENTE), any())).thenReturn(java.util.List.of());
        assertThrows(RuntimeException.class, () -> service.invite(1,
                new br.com.bw.backend.dto.request.ConviteAdminPostRequestDTO(
                        "Ana Silva", "ana@example.com", null)));
    }

    @Test
    void prefersCompanyTradeNameAndAllowsAlreadyInactiveAdminToRemainInactive() {
        var invites = mock(ConviteAdminRepository.class);
        var users = mock(UsuarioRepository.class);
        var tokens = mock(TokenService.class);
        var company = Empresa.builder().id(10).razaoSocial("Razão Social")
                .nomeFantasia("Nome Fantasia").build();
        var pending = ConviteAdmin.builder().nomeCompleto("Ana Silva").email("ana@example.com")
                .empresa(company).status(StatusConvite.PENDENTE)
                .expiraEm(LocalDateTime.now().plusHours(1)).build();
        when(tokens.hash("token")).thenReturn("hash");
        when(invites.findByTokenHash("hash")).thenReturn(Optional.of(pending));
        var admin = Usuario.builder().id(1).perfil(Perfil.ADMIN).empresa(company).ativo(true).build();
        var inactive = Usuario.builder().id(2).perfil(Perfil.ADMIN).empresa(company).ativo(false).build();
        var noCompany = Usuario.builder().id(3).perfil(Perfil.ADMIN).ativo(true).build();
        var unknownActiveState = Usuario.builder().id(4).perfil(Perfil.ADMIN)
                .empresa(company).ativo(null).build();
        when(users.findById(1)).thenReturn(Optional.of(admin));
        when(users.findById(2)).thenReturn(Optional.of(inactive));
        when(users.findByEmpresaIdAndPerfilOrderByIdAsc(10, Perfil.ADMIN))
                .thenReturn(java.util.List.of(admin, inactive, noCompany, unknownActiveState));
        var service = new ConviteAdminService(invites, users, tokens, mock(PasswordEncoder.class),
                mock(EmailService.class));

        assertEquals("Nome Fantasia", service.validate("token").nomeEmpresa());
        service.deactivate(1, 2);
        assertFalse(inactive.getAtivo());
    }
}
