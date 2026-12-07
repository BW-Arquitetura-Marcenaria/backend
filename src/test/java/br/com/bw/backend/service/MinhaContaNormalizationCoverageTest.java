package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.MinhaContaPutRequestDTO;
import br.com.bw.backend.entity.Empresa;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.mapper.MinhaContaMapper;
import br.com.bw.backend.repository.UsuarioRepository;
import br.com.bw.backend.security.UsuarioLogado;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class MinhaContaNormalizationCoverageTest {

    @Test
    void normalizesOptionalContactFieldsAndClearsBlankCompanyName() {
        UsuarioRepository users = mock(UsuarioRepository.class);
        MinhaContaService service = new MinhaContaService(
                users, mock(org.springframework.security.crypto.password.PasswordEncoder.class),
                mock(MinhaContaMapper.class));
        Usuario person = Usuario.builder().id(22).email("person@example.com").build();
        Empresa company = Empresa.builder().razaoSocial("Original").nomeFantasia("Original").build();
        Usuario business = Usuario.builder().id(23).email("business@example.com").empresa(company).build();
        when(users.findById(22)).thenReturn(Optional.of(person));
        when(users.findById(23)).thenReturn(Optional.of(business));

        try (var loggedIn = mockStatic(UsuarioLogado.class)) {
            loggedIn.when(UsuarioLogado::id).thenReturn(22);
            service.update(form("  Person ", "  User ", "   ", "@@@", null, "   "));

            assertNull(person.getOrigemContato());
            assertNull(person.getInstagramUsername());
            assertEquals("Person", person.getNome());

            service.update(form("Person", "User", null, "   ", null, null));
            assertNull(person.getInstagramUsername());

            loggedIn.when(UsuarioLogado::id).thenReturn(23);
            service.update(form("Business", "Owner", "Referral", " @brand ", "   ", "Business Ltda"));
            assertEquals("Referral", business.getOrigemContato());
            assertEquals("brand", business.getInstagramUsername());
            assertNull(company.getNomeFantasia());
            assertEquals("Business Ltda", company.getRazaoSocial());

            service.update(form("Business", "Owner", null, null, "Brand", "Business Ltda"));
            assertEquals("Brand", company.getNomeFantasia());
        }
    }

    private static MinhaContaPutRequestDTO form(
            String nome, String sobrenome, String origem, String instagram, String nomeFantasia, String razaoSocial) {
        return new MinhaContaPutRequestDTO(nome, sobrenome, LocalDate.of(1990, 1, 1),
                "new@example.com", "11999999999", origem, instagram, razaoSocial,
                nomeFantasia, null, null, null);
    }
}
