package br.com.bw.backend.service;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class ServiceInstantiationTest {

    @Test
    void instantiateAllServicesWithMocks() throws Exception {
        String[] classes = new String[] {
                "br.com.bw.backend.service.TokenService",
                "br.com.bw.backend.service.ChatRateLimitService",
                "br.com.bw.backend.service.ChatLogService",
                "br.com.bw.backend.service.CalendarioService",
                "br.com.bw.backend.service.ReferenciaService",
                "br.com.bw.backend.service.CadastroService",
                "br.com.bw.backend.service.AuthService",
                "br.com.bw.backend.service.ReferenciaPdfExportService",
                "br.com.bw.backend.service.AssistenteService",
                "br.com.bw.backend.service.ReferenciaExcelExportService",
                "br.com.bw.backend.service.AssinaturaContratoService",
                "br.com.bw.backend.service.RastreabilidadeService",
                "br.com.bw.backend.service.AgendamentoService",
                "br.com.bw.backend.service.ProjetoService",
                "br.com.bw.backend.service.N8nAssistenteService",
                "br.com.bw.backend.service.MinhaContaService",
                "br.com.bw.backend.service.LeadInstagramService",
                "br.com.bw.backend.service.GoogleTokenEncryptionService",
                "br.com.bw.backend.service.GoogleCalendarSincronizacaoJob",
                "br.com.bw.backend.service.GoogleCalendarService",
                "br.com.bw.backend.service.FunilService",
                "br.com.bw.backend.service.FluxoFinanceiroService",
                "br.com.bw.backend.service.FinanceiroService",
                "br.com.bw.backend.service.FinanceiroExcelImportService",
                "br.com.bw.backend.service.FinanceiroExcelExportService",
                "br.com.bw.backend.service.ClienteIntegracaoService",
                "br.com.bw.backend.service.CredenciaisGoogleCalendarService",
                "br.com.bw.backend.service.EstadoOAuthGoogleService",
                "br.com.bw.backend.service.ClienteConviteService",
                "br.com.bw.backend.service.ConviteAdminService",
                "br.com.bw.backend.service.ContaAdminService",
                "br.com.bw.backend.service.EmailService",
                "br.com.bw.backend.service.ClicksignClient",
                "br.com.bw.backend.service.ChatService"
        };

        // also try to instantiate controllers (will be mocked where possible)
        String[] controllers = new String[] {
                "br.com.bw.backend.controller.ReferenciaController",
                "br.com.bw.backend.controller.RastreabilidadeController",
                "br.com.bw.backend.controller.ProjetoController",
                "br.com.bw.backend.controller.MinhaContaController",
                "br.com.bw.backend.controller.LeadIntegracaoController",
                "br.com.bw.backend.controller.GoogleCalendarOAuthController",
                "br.com.bw.backend.controller.GoogleCalendarOAuthCallbackController",
                "br.com.bw.backend.controller.GoogleCalendarController",
                "br.com.bw.backend.controller.FunilController",
                "br.com.bw.backend.controller.FluxoFinanceiroController",
                "br.com.bw.backend.controller.FinanceiroController",
                "br.com.bw.backend.controller.ConviteAdminController",
                "br.com.bw.backend.controller.ContaAdminController",
                "br.com.bw.backend.controller.ClienteIntegracaoController",
                "br.com.bw.backend.controller.ClienteConviteController",
                "br.com.bw.backend.controller.ClicksignWebhookController",
                "br.com.bw.backend.controller.ChatLogIntegracaoController",
                "br.com.bw.backend.controller.ChatController",
                "br.com.bw.backend.controller.CadastroController",
                "br.com.bw.backend.controller.AuthController",
                "br.com.bw.backend.controller.AssistenteController",
                "br.com.bw.backend.controller.AssinaturaContratoController",
                "br.com.bw.backend.controller.AgendamentoController",
                "br.com.bw.backend.controller.AdministradorController",
                "br.com.bw.backend.controller.AdminChatController"
        };

        for (String cn : classes) {
            Class<?> cls = Class.forName(cn);

            Constructor<?>[] ctors = cls.getConstructors();
            Object instance;
            if (ctors.length == 0) {
                // no public constructor, try default
                instance = cls.getDeclaredConstructor().newInstance();
            } else {
                Constructor<?> ctor = ctors[0];
                Class<?>[] pts = ctor.getParameterTypes();
                Object[] args = new Object[pts.length];
                for (int i = 0; i < pts.length; i++) {
                    Class<?> pt = pts[i];
                    if (pt.isPrimitive()) {
                        if (pt == boolean.class) args[i] = false;
                        else if (pt == byte.class) args[i] = (byte) 0;
                        else if (pt == short.class) args[i] = (short) 0;
                        else if (pt == int.class) args[i] = 0;
                        else if (pt == long.class) args[i] = 0L;
                        else if (pt == float.class) args[i] = 0f;
                        else if (pt == double.class) args[i] = 0d;
                        else args[i] = 0;
                    } else if (pt == String.class
                            && cls == br.com.bw.backend.service.GoogleTokenEncryptionService.class) {
                        args[i] = Base64.getEncoder().encodeToString(new byte[32]);
                    } else if (pt == String.class) {
                        args[i] = "test";
                    } else if (pt == BigDecimal.class) {
                        args[i] = BigDecimal.ZERO;
                    } else {
                        try {
                            args[i] = Mockito.mock(pt);
                        } catch (Exception e) {
                            // fallback: try null
                            args[i] = null;
                        }
                    }
                }
                instance = ctor.newInstance(args);
            }
            assertNotNull(instance, () -> "Could not instantiate " + cn);
        }
    }
}
