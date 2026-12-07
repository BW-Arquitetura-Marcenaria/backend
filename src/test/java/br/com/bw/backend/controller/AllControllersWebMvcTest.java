package br.com.bw.backend.controller;

import br.com.bw.backend.service.*;
import br.com.bw.backend.mapper.ReferenciaMapper;
import br.com.bw.backend.security.JwtService;
import br.com.bw.backend.config.GoogleCalendarProperties;
import br.com.bw.backend.config.ClicksignProperties;
import br.com.bw.backend.mapper.RastreabilidadeMapper;
import br.com.bw.backend.mapper.ProjetoMapper;
import br.com.bw.backend.mapper.FinanceiroMapper;
import br.com.bw.backend.mapper.AssinaturaContratoMapper;
import br.com.bw.backend.mapper.AgendamentoMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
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
    @MockitoBean private ReferenciaService referenciaService;
    @MockitoBean private ReferenciaPdfExportService referenciaPdfExportService;
    @MockitoBean private ReferenciaExcelExportService referenciaExcelExportService;
    @MockitoBean private RastreabilidadeService rastreabilidadeService;
    @MockitoBean private ProjetoService projetoService;
    @MockitoBean private MinhaContaService minhaContaService;
    @MockitoBean private LeadInstagramService leadInstagramService;
    @MockitoBean private GoogleCalendarService googleCalendarService;
    @MockitoBean private EstadoOAuthGoogleService estadoOAuthGoogleService;
    @MockitoBean private CredenciaisGoogleCalendarService credenciaisGoogleCalendarService;
    @MockitoBean private FunilService funilService;
    @MockitoBean private FluxoFinanceiroService fluxoFinanceiroService;
    @MockitoBean private FinanceiroService financeiroService;
    @MockitoBean private FinanceiroExcelExportService financeiroExcelExportService;
    @MockitoBean private FinanceiroExcelImportService financeiroExcelImportService;
    @MockitoBean private ConviteAdminService conviteAdminService;
    @MockitoBean private ContaAdminService contaAdminService;
    @MockitoBean private ClienteIntegracaoService clienteIntegracaoService;
    @MockitoBean private ClienteConviteService clienteConviteService;
    @MockitoBean private AssinaturaContratoService assinaturaContratoService;
    @MockitoBean private ChatLogService chatLogService;
    @MockitoBean private ChatService chatService;
    @MockitoBean private CadastroService cadastroService;
    @MockitoBean private AuthService authService;
    @MockitoBean private AssistenteService assistenteService;
    @MockitoBean private AgendamentoService agendamentoService;
    @MockitoBean private EmailService emailService;
    @MockitoBean private ClicksignClient clicksignClient;
    @MockitoBean private GoogleCalendarProperties googleCalendarProperties;
    @MockitoBean private ClicksignProperties clicksignProperties;
    @MockitoBean private RastreabilidadeMapper rastreabilidadeMapper;
    @MockitoBean private ProjetoMapper projetoMapper;
    @MockitoBean private FinanceiroMapper financeiroMapper;
    @MockitoBean private AssinaturaContratoMapper assinaturaContratoMapper;
    @MockitoBean private AgendamentoMapper agendamentoMapper;
    @MockitoBean private ReferenciaMapper referenciaMapper;
    @MockitoBean private JwtService jwtService;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }
}
