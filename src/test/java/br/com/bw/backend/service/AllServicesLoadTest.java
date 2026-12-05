package br.com.bw.backend.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class AllServicesLoadTest {

    @Test
    void loadAllServiceClasses() throws Exception {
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
                "br.com.bw.backend.service.ChatService",
                "br.com.bw.backend.service.N8nAssistenteService"
        };

        for (String cn : classes) {
            Class<?> c = Class.forName(cn);
            assertNotNull(c, () -> "Class not found: " + cn);
        }
    }
}
