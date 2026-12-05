package br.com.bw.backend.controller;

import br.com.bw.backend.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@WebMvcTest(controllers = {
        ReferenciaController.class,
        RastreabilidadeController.class,
        ProjetoController.class,
        MinhaContaController.class,
        LeadIntegracaoController.class,
        GoogleCalendarOAuthController.class,
        GoogleCalendarOAuthCallbackController.class,
        GoogleCalendarController.class,
        FunilController.class,
        FluxoFinanceiroController.class,
        FinanceiroController.class,
        ConviteAdminController.class,
        ContaAdminController.class,
        ClienteIntegracaoController.class,
        ClienteConviteController.class,
        ClicksignWebhookController.class,
        ChatLogIntegracaoController.class,
        ChatController.class,
        CadastroController.class,
        AuthController.class,
        AssistenteController.class,
        AssinaturaContratoController.class,
        AgendamentoController.class,
        AdministradorController.class,
        AdminChatController.class
})
@AutoConfigureMockMvc(addFilters = false)
public class AllControllersWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    // mock all services used by controllers
    @MockBean private ReferenciaService referenciaService;
    @MockBean private ReferenciaPdfExportService referenciaPdfExportService;
    @MockBean private ReferenciaExcelExportService referenciaExcelExportService;
    @MockBean private RastreabilidadeService rastreabilidadeService;
    @MockBean private ProjetoService projetoService;
    @MockBean private MinhaContaService minhaContaService;
    @MockBean private LeadInstagramService leadInstagramService;
    @MockBean private GoogleCalendarService googleCalendarService;
    @MockBean private EstadoOAuthGoogleService estadoOAuthGoogleService;
    @MockBean private CredenciaisGoogleCalendarService credenciaisGoogleCalendarService;
    @MockBean private FunilService funilService;
    @MockBean private FluxoFinanceiroService fluxoFinanceiroService;
    @MockBean private FinanceiroService financeiroService;
    @MockBean private FinanceiroExcelExportService financeiroExcelExportService;
    @MockBean private FinanceiroExcelImportService financeiroExcelImportService;
    @MockBean private ConviteAdminService conviteAdminService;
    @MockBean private ContaAdminService contaAdminService;
    @MockBean private ClienteIntegracaoService clienteIntegracaoService;
    @MockBean private ClienteConviteService clienteConviteService;
    @MockBean private AssinaturaContratoService assinaturaContratoService;
    @MockBean private ChatLogService chatLogService;
    @MockBean private ChatService chatService;
    @MockBean private CadastroService cadastroService;
    @MockBean private AuthService authService;
    @MockBean private AssistenteService assistenteService;
    @MockBean private AgendamentoService agendamentoService;
    @MockBean private EmailService emailService;
    @MockBean private ClicksignClient clicksignClient;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }
}
