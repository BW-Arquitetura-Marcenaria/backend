package br.com.bw.backend.service;

import br.com.bw.backend.entity.Empresa;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.repository.EnderecoRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContaAdminServiceTest {

    @Test
    void updateAddress_validates_cep_and_uf() {
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        EnderecoRepository enderecoRepo = mock(EnderecoRepository.class);
        var passwordEncoder = mock(org.springframework.security.crypto.password.PasswordEncoder.class);

        ContaAdminService svc = new ContaAdminService(userRepo, enderecoRepo, passwordEncoder);

        Usuario admin = new Usuario();
        admin.setId(1);
        admin.setPerfil(br.com.bw.backend.entity.enums.Perfil.ADMIN);
        Empresa empresa = new Empresa();
        empresa.setId(2);
        admin.setEmpresa(empresa);

        try (var ms = org.mockito.Mockito.mockStatic(br.com.bw.backend.security.UsuarioLogado.class)) {
            ms.when(br.com.bw.backend.security.UsuarioLogado::id).thenReturn(1);
            when(userRepo.findById(1)).thenReturn(java.util.Optional.of(admin));

            var dto = new br.com.bw.backend.dto.request.ContaAdminEnderecoPutRequestDTO("123", "Rua", "1", "", "Bairro", "Cidade", "SP");
            // invalid cep length -> expect BusinessValidationException
            assertThrows(br.com.bw.backend.exception.BusinessValidationException.class, () -> svc.updateAddress(dto));
        }
    }
}
