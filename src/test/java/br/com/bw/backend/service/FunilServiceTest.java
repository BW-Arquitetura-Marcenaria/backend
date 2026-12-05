package br.com.bw.backend.service;

import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.repository.LeadInstagramRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FunilServiceTest {

    @Test
    void findAll_throws_on_invalid_origin() {
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        FunilService svc = new FunilService(leadRepo, userRepo);

        assertThrows(RuntimeException.class, () -> svc.findAll("invalid"));
    }

    @Test
    void findDetailsById_throws_when_not_found() {
        LeadInstagramRepository leadRepo = mock(LeadInstagramRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        FunilService svc = new FunilService(leadRepo, userRepo);

        when(userRepo.findById(1)).thenReturn(java.util.Optional.empty());
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> svc.findDetailsById(1));
    }
}
