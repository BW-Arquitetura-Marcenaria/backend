package br.com.bw.backend.service;

import br.com.bw.backend.entity.Projeto;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.entity.enums.StatusProjeto;
import br.com.bw.backend.exception.NotFoundException;
import br.com.bw.backend.repository.ProjetoRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import br.com.bw.backend.security.UsuarioLogado;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetoServiceCoverageTest {

    @Test
    void clientListingAndLookupAreScopedToLoggedInClient() {
        var projects = mock(ProjetoRepository.class);
        var service = new ProjetoService(projects, mock(UsuarioRepository.class));
        var pageable = PageRequest.of(0, 10);
        var expected = new PageImpl<>(List.<Projeto>of());
        when(projects.findByClienteId(22, pageable)).thenReturn(expected);
        when(projects.findByIdAndClienteId(3, 22)).thenReturn(Optional.of(Projeto.builder().id(3).build()));

        try (var ignored = mockStatic(UsuarioLogado.class)) {
            when(UsuarioLogado.isAdmin()).thenReturn(false);
            when(UsuarioLogado.id()).thenReturn(22);
            assertSame(expected, service.findAll(pageable));
            assertEquals(3, service.findById(3).getId());
            when(projects.findByIdAndClienteId(4, 22)).thenReturn(Optional.empty());
            assertThrows(NotFoundException.class, () -> service.findById(4));
        }
    }

    @Test
    void saveDefaultsStatusAndUpdateKeepsExistingClientAndId() {
        var projects = mock(ProjetoRepository.class);
        var users = mock(UsuarioRepository.class);
        var service = new ProjetoService(projects, users);
        var client = Usuario.builder().id(22).build();
        when(users.findById(22)).thenReturn(Optional.of(client));
        when(projects.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var newProject = Projeto.builder().build();

        assertSame(newProject, service.save(newProject, 22));
        assertSame(client, newProject.getCliente());
        assertEquals(StatusProjeto.PLANEJAMENTO, newProject.getStatus());

        var explicitlyScheduled = Projeto.builder().status(StatusProjeto.EM_EXECUCAO).build();
        service.save(explicitlyScheduled, 22);
        assertEquals(StatusProjeto.EM_EXECUCAO, explicitlyScheduled.getStatus());

        var existing = Projeto.builder().id(3).cliente(client).build();
        when(projects.findById(3)).thenReturn(Optional.of(existing));
        var change = Projeto.builder().id(90).cliente(Usuario.builder().id(99).build()).build();
        try (var ignored = mockStatic(UsuarioLogado.class)) {
            when(UsuarioLogado.isAdmin()).thenReturn(true);
            assertSame(change, service.update(3, change));
        }
        assertEquals(3, change.getId());
        assertSame(client, change.getCliente());
        assertEquals(StatusProjeto.PLANEJAMENTO, change.getStatus());

        var statusChange = Projeto.builder().status(StatusProjeto.CONCLUIDO).build();
        try (var ignored = mockStatic(UsuarioLogado.class)) {
            when(UsuarioLogado.isAdmin()).thenReturn(true);
            assertSame(statusChange, service.update(3, statusChange));
        }
        assertEquals(StatusProjeto.CONCLUIDO, statusChange.getStatus());

        assertThrows(NotFoundException.class, () -> service.save(Projeto.builder().build(), 23));
    }

    @Test
    void updateAndDeleteUseTheFoundProject() {
        var projects = mock(ProjetoRepository.class);
        var service = new ProjetoService(projects, mock(UsuarioRepository.class));
        var found = Projeto.builder().id(8).build();
        when(projects.findById(8)).thenReturn(Optional.of(found));
        try (var ignored = mockStatic(UsuarioLogado.class)) {
            when(UsuarioLogado.isAdmin()).thenReturn(true);
            service.delete(8);
            verify(projects).delete(found);
        }
    }
}
