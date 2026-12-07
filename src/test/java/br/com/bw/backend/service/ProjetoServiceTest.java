package br.com.bw.backend.service;

import br.com.bw.backend.entity.Projeto;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.repository.ProjetoRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import br.com.bw.backend.security.UsuarioLogado;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetoServiceTest {

    @AfterEach
    void after() {
        // clear any security context usage in UsuarioLogado
    }

    @Test
    void findAll_uses_admin_or_cliente_branch() {
        ProjetoRepository repo = mock(ProjetoRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);

        ProjetoService svc = new ProjetoService(repo, userRepo);

        // simulate admin
        try (var ignored = org.mockito.Mockito.mockStatic(UsuarioLogado.class)) {
            when(UsuarioLogado.isAdmin()).thenReturn(true);
            when(repo.findAll(any(org.springframework.data.domain.Pageable.class))).thenReturn(new PageImpl<>(List.of()));
            svc.findAll(PageRequest.of(0, 10));
            verify(repo).findAll(any(org.springframework.data.domain.Pageable.class));
        }
    }

    @Test
    void findAll_preserves_pagination_beyond_first_hundred_projects() {
        ProjetoRepository repo = mock(ProjetoRepository.class);
        ProjetoService svc = new ProjetoService(repo, mock(UsuarioRepository.class));
        var page = PageRequest.of(1, 100);
        var expected = new PageImpl<>(List.of(new Projeto()), page, 101);
        try (var ignored = org.mockito.Mockito.mockStatic(UsuarioLogado.class)) {
            when(UsuarioLogado.isAdmin()).thenReturn(true);
            when(repo.findAll(page)).thenReturn(expected);
            assertSame(expected, svc.findAll(page));
            assertEquals(2, expected.getTotalPages());
            assertTrue(expected.isLast());
            verify(repo).findAll(page);
        }
    }

    @Test
    void findById_throws_when_not_found() {
        ProjetoRepository repo = mock(ProjetoRepository.class);
        UsuarioRepository userRepo = mock(UsuarioRepository.class);
        ProjetoService svc = new ProjetoService(repo, userRepo);

        try (var ignored = org.mockito.Mockito.mockStatic(UsuarioLogado.class)) {
            when(UsuarioLogado.isAdmin()).thenReturn(true);
            when(repo.findById(1)).thenReturn(Optional.empty());
            assertThrows(NotFoundException.class, () -> svc.findById(1));
        }
    }
}
