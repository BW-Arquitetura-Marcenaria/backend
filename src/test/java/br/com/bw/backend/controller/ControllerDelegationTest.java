package br.com.bw.backend.controller;

import br.com.bw.backend.dto.request.AgendamentoDecisaoPutRequestDTO;
import br.com.bw.backend.dto.request.AgendamentoPostRequestDTO;
import br.com.bw.backend.entity.Agendamento;
import br.com.bw.backend.mapper.AgendamentoMapper;
import br.com.bw.backend.mapper.AssinaturaContratoMapper;
import br.com.bw.backend.service.AgendamentoService;
import br.com.bw.backend.service.AssinaturaContratoService;
import br.com.bw.backend.service.AssistenteService;
import br.com.bw.backend.service.AuthService;
import br.com.bw.backend.service.CadastroService;
import br.com.bw.backend.service.ChatLogService;
import br.com.bw.backend.service.ClienteIntegracaoService;
import br.com.bw.backend.service.ConviteAdminService;
import br.com.bw.backend.service.LeadInstagramService;
import br.com.bw.backend.service.SenhaService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ControllerDelegationTest {

    @Test
    void delegatesAuthenticationAndAssistantRequests() {
        AuthService authService = mock(AuthService.class);
        SenhaService senhaService = mock(SenhaService.class);
        AuthController auth = new AuthController(authService, senhaService);
        auth.login(null);
        verify(authService).login(null);

        AssistenteService assistenteService = mock(AssistenteService.class);
        AssistenteController assistant = new AssistenteController(assistenteService);
        assistant.findHistory(7);
        assistant.sendMessage(7, null);
        verify(assistenteService).findHistory(7);
        verify(assistenteService).sendMessage(7, null);
    }

    @Test
    void delegatesCadastroAndIntegrationRequests() {
        CadastroService cadastroService = mock(CadastroService.class);
        CadastroController cadastro = new CadastroController(cadastroService);
        assertEquals(201, cadastro.register(null).getStatusCode().value());
        assertEquals(201, cadastro.registerDirect(null).getStatusCode().value());
        assertEquals(200, cadastro.validate("token").getStatusCode().value());
        verify(cadastroService).register(null);
        verify(cadastroService).registerDirect(null);
        verify(cadastroService).validate("token");

        ClienteIntegracaoService clienteService = mock(ClienteIntegracaoService.class);
        new ClienteIntegracaoController(clienteService).findByInstagram("instagram-id");
        verify(clienteService).findByInstagram("instagram-id");

        ChatLogService chatLogService = mock(ChatLogService.class);
        assertEquals(201, new ChatLogIntegracaoController(chatLogService)
                .register(null).getStatusCode().value());
        verify(chatLogService).register(null);

        LeadInstagramService leadService = mock(LeadInstagramService.class);
        assertEquals(200, new LeadIntegracaoController(leadService)
                .register(null).getStatusCode().value());
        verify(leadService).register(null);
    }

    @Test
    void delegatesAdministratorAndInvitationRequests() {
        ConviteAdminService service = mock(ConviteAdminService.class);
        AdministradorController administrators = new AdministradorController(service);
        administrators.findAll(11);
        administrators.invite(11, null);
        administrators.deactivate(11, 12);
        verify(service).findAll(11);
        verify(service).invite(11, null);
        verify(service).deactivate(11, 12);

        ConviteAdminController invitation = new ConviteAdminController(service);
        invitation.validate("token");
        invitation.accept(null);
        invitation.reject(null);
        verify(service).validate("token");
        verify(service).accept(null);
        verify(service).reject(null);
    }

    @Test
    void delegatesAllAgendamentoOperations() {
        AgendamentoService service = mock(AgendamentoService.class);
        AgendamentoMapper mapper = mock(AgendamentoMapper.class);
        AgendamentoController controller = new AgendamentoController(service, mapper);
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(7);
        AgendamentoPostRequestDTO request = new AgendamentoPostRequestDTO(
                "visita", "detalhes", LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));
        when(service.findAll()).thenReturn(List.of(mock(Agendamento.class)));

        assertEquals(201, controller.request(authentication, request).getStatusCode().value());
        assertEquals(201, controller.createAsAdmin(authentication, request).getStatusCode().value());
        assertEquals(200, controller.findAll().getStatusCode().value());
        assertEquals(200, controller.approve(1, new AgendamentoDecisaoPutRequestDTO("ok"))
                .getStatusCode().value());
        assertEquals(200, controller.reject(1, new AgendamentoDecisaoPutRequestDTO("no"))
                .getStatusCode().value());
        verify(service).request(7, "visita", "detalhes", request.inicio(), request.fim());
        verify(service).createAndApproveAsAdmin(
                7, "visita", "detalhes", request.inicio(), request.fim(), "Criado diretamente pelo admin.");
        verify(service).findAll();
        verify(service).approve(1, "ok");
        verify(service).reject(1, "no");
    }

    @Test
    void delegatesAssinaturaOperations() {
        AssinaturaContratoService service = mock(AssinaturaContratoService.class);
        AssinaturaContratoMapper mapper = mock(AssinaturaContratoMapper.class);
        AssinaturaContratoController controller = new AssinaturaContratoController(service, mapper);

        assertEquals(201, controller.send(3, new MockMultipartFile("arquivo", new byte[0]), List.of())
                .getStatusCode().value());
        controller.list(3);
        controller.get(3, 5);

        verify(service).sendForSignature(eq(3), any(), any());
        verify(service).listByProjectId(3);
        verify(service).findByProjectAndId(3, 5);
    }
}
