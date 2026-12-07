package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.*;
import br.com.bw.backend.entity.*;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.exception.ConflictException;
import br.com.bw.backend.mapper.MinhaContaMapper;
import br.com.bw.backend.repository.*;
import br.com.bw.backend.security.UsuarioLogado;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountCoverageTest {
    private final UsuarioRepository users = mock(UsuarioRepository.class);
    private final EnderecoRepository addresses = mock(EnderecoRepository.class);
    private final PasswordEncoder passwords = mock(PasswordEncoder.class);
    private final MinhaContaMapper mapper = mock(MinhaContaMapper.class);
    private final ContaAdminService adminService = new ContaAdminService(users, addresses, passwords);
    private final MinhaContaService accountService = new MinhaContaService(users, passwords, mapper);

    private Usuario user(Perfil perfil) {
        Usuario user = new Usuario();
        user.setId(1);
        user.setPerfil(perfil);
        user.setEmail("old@example.com");
        user.setSenhaHash("hash");
        Empresa company = new Empresa();
        company.setId(2);
        company.setCnpj("12.345");
        user.setEmpresa(company);
        when(users.findById(1)).thenReturn(Optional.of(user));
        return user;
    }

    private MinhaContaPutRequestDTO account(String email, String company, String instagram,
                                            String old, String next, String confirm) {
        return new MinhaContaPutRequestDTO(" Nome ", " Sobrenome ", null, email, " 123 ",
                " contato ", instagram, company, " fantasia ", old, next, confirm);
    }

    @Test
    void administrativeAccountUpdatesCompanyAddressAndPassword() {
        Usuario admin = user(Perfil.ADMIN);
        try (var logged = mockStatic(UsuarioLogado.class)) {
            logged.when(UsuarioLogado::id).thenReturn(1);
            assertNotNull(adminService.find());
            adminService.updateCompany(new ContaAdminEmpresaPutRequestDTO(" Empresa ", " Loja ", " 123 "));
            assertEquals("Empresa", admin.getEmpresa().getRazaoSocial());
            assertEquals("Loja", admin.getEmpresa().getNomeFantasia());
            assertThrows(BusinessValidationException.class, () -> adminService.updateAddress(
                    new ContaAdminEnderecoPutRequestDTO("12345678", "Rua", "1", null, "Bairro", "Cidade", "123")));
            adminService.updateAddress(new ContaAdminEnderecoPutRequestDTO(
                    "12345-678", " Rua ", " 1 ", " ap ", " Bairro ", " Cidade ", " sp "));
            var address = org.mockito.ArgumentCaptor.forClass(Endereco.class);
            verify(addresses).save(address.capture());
            assertEquals("12345678", address.getValue().getCep());
            assertEquals("SP", address.getValue().getUf());
            when(addresses.findByEmpresaId(2)).thenReturn(Optional.of(address.getValue()));
            assertNotNull(adminService.find().endereco());

            assertThrows(BusinessValidationException.class, () -> adminService.changePassword(
                    new ContaAdminSegurancaPutRequestDTO("wrong", "old", "newpass12", "newpass12")));
            assertThrows(BusinessValidationException.class, () -> adminService.changePassword(
                    new ContaAdminSegurancaPutRequestDTO("12345", "old", "newpass12", "newpass12")));
            when(passwords.matches("old", "hash")).thenReturn(true);
            assertThrows(BusinessValidationException.class, () -> adminService.changePassword(
                    new ContaAdminSegurancaPutRequestDTO("12345", "old", "short", "short")));
            assertThrows(BusinessValidationException.class, () -> adminService.changePassword(
                    new ContaAdminSegurancaPutRequestDTO("12345", "old", "newpass12", "different")));
            when(passwords.matches("password", "hash")).thenReturn(true);
            assertThrows(BusinessValidationException.class, () -> adminService.changePassword(
                    new ContaAdminSegurancaPutRequestDTO("12345", "password", "password", "password")));
            when(passwords.encode("newpass12")).thenReturn("new-hash");
            adminService.changePassword(new ContaAdminSegurancaPutRequestDTO("12345", "old", "newpass12", "newpass12"));
            assertEquals("new-hash", admin.getSenhaHash());
            admin.setEmpresa(null);
            assertThrows(ResponseStatusException.class, adminService::find);
            admin.setPerfil(null);
            assertThrows(ResponseStatusException.class, adminService::find);
            when(users.findById(1)).thenReturn(Optional.empty());
            assertThrows(ResponseStatusException.class, adminService::find);
        }
    }

    @Test
    void personalAccountUpdatesAndValidatesPassword() {
        Usuario user = user(null);
        try (var logged = mockStatic(UsuarioLogado.class)) {
            logged.when(UsuarioLogado::id).thenReturn(1);
            accountService.find();
            when(users.existsByEmail("new@example.com")).thenReturn(true);
            assertThrows(ConflictException.class, () -> accountService.update(account("NEW@example.com", "Company", null, null, null, null)));
            assertThrows(BusinessValidationException.class, () -> accountService.update(account("old@example.com", " ", null, null, null, null)));
            assertThrows(BusinessValidationException.class, () -> accountService.update(account("old@example.com", "Company", null, "old", null, null)));
            assertThrows(BusinessValidationException.class, () -> accountService.update(account("old@example.com", "Company", null, "old", "newpass12", "newpass12")));
            when(passwords.matches("old", "hash")).thenReturn(true);
            assertThrows(BusinessValidationException.class, () -> accountService.update(account("old@example.com", "Company", null, "old", "short", "short")));
            assertThrows(BusinessValidationException.class, () -> accountService.update(account("old@example.com", "Company", null, "old", "newpass12", "different")));
            when(passwords.matches("password", "hash")).thenReturn(true);
            assertThrows(BusinessValidationException.class, () -> accountService.update(account("old@example.com", "Company", null, "password", "password", "password")));
            when(passwords.encode("newpass12")).thenReturn("new-hash");
            accountService.update(account("old@example.com", " Company ", " @@name ", "old", "newpass12", "newpass12"));
            assertEquals("new-hash", user.getSenhaHash());
            assertEquals("name", user.getInstagramUsername());
            assertEquals("Company", user.getEmpresa().getRazaoSocial());
            user.setPerfil(Perfil.ADMIN);
            assertThrows(BusinessValidationException.class, () -> accountService.update(account("old@example.com", null, null, "old", "newpass12", "newpass12")));
            accountService.update(account("old@example.com", null, "@@", null, null, null));
            assertNull(user.getInstagramUsername());
            assertEquals("123", user.getTelefone());
        }
    }
}
