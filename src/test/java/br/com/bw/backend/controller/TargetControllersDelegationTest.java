package br.com.bw.backend.controller;

import br.com.bw.backend.dto.request.*;
import br.com.bw.backend.dto.response.*;
import br.com.bw.backend.entity.*;
import br.com.bw.backend.mapper.*;
import br.com.bw.backend.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TargetControllersDelegationTest {
    @Test
    void financeiroDelegatesCrudReportsAndImports() {
        var service = mock(FinanceiroService.class);
        var export = mock(FinanceiroExcelExportService.class);
        var imports = mock(FinanceiroExcelImportService.class);
        var mapper = mock(FinanceiroMapper.class);
        var controller = new FinanceiroController(service, export, imports, mapper);
        var entity = mock(Financeiro.class);
        var response = mock(FinanceiroGetResponseDTO.class);
        var post = mock(FinanceiroPostRequestDTO.class);
        var put = mock(FinanceiroPutRequestDTO.class);
        var page = PageRequest.of(0, 3);
        var entities = new PageImpl<>(List.of(entity));
        var responses = new PageImpl<>(List.of(response));
        when(service.findAll(page)).thenReturn(entities);
        when(mapper.toFinanceiroGetResponseDTO(entities)).thenReturn(responses);
        when(service.findById(4)).thenReturn(entity);
        when(mapper.toFinanceiro(post)).thenReturn(entity);
        when(mapper.toFinanceiro(put)).thenReturn(entity);
        when(service.save(entity)).thenReturn(entity);
        when(service.update(4, entity)).thenReturn(entity);
        when(mapper.toFinanceiroGetResponseDTO(entity)).thenReturn(response);
        var kpis = mock(FinanceiroKpiGetResponseDTO.class);
        when(service.getKpis()).thenReturn(kpis);
        var monthly = List.of(mock(FinanceiroReceitaDespesaMensalGetResponseDTO.class));
        when(service.getMonthlyComparison(6)).thenReturn(monthly);
        var file = new MockMultipartFile("arquivo", new byte[]{1});
        var imported = mock(FinanceiroImportPostResponseDTO.class);
        when(imports.importExcel(file)).thenReturn(imported);
        byte[] bytes = {1, 2};
        when(export.exportExcel()).thenReturn(bytes);

        assertSame(responses, controller.findAll(page).getBody());
        assertSame(kpis, controller.getKpis().getBody());
        assertSame(monthly, controller.getMonthlyComparison(6).getBody());
        assertSame(response, controller.findById(4).getBody());
        assertEquals(201, controller.save(post).getStatusCode().value());
        assertSame(response, controller.update(4, put).getBody());
        var exported = controller.exportExcel();
        assertArrayEquals(bytes, exported.getBody());
        assertTrue(exported.getHeaders().getFirst("Content-Disposition").contains(".xlsx"));
        assertSame(imported, controller.importExcel(file).getBody());
        assertEquals(204, controller.delete(4).getStatusCode().value());
        verify(service).save(entity);
        verify(service).update(4, entity);
        verify(service).delete(4);
    }

    @Test
    void chatDelegatesForClientAndAdministrator() {
        var service = mock(ChatService.class);
        var client = new ChatController(service);
        var admin = new AdminChatController(service);
        var message = mock(MensagemChatPostRequestDTO.class);
        var sent = mock(MensagemChatGetResponseDTO.class);
        var unread = mock(NaoLidasGetResponseDTO.class);
        var summary = mock(ResumoAtendimentoGetResponseDTO.class);
        when(service.sendAsClient(1, message)).thenReturn(sent);
        when(service.reply(2, 1, message)).thenReturn(sent);
        when(service.getClientUnread(1)).thenReturn(unread);
        when(service.getAdminUnread(2)).thenReturn(unread);
        when(service.getAttendanceSummary(2, 1)).thenReturn(summary);
        var history = List.of(sent);
        when(service.getClientHistory(1, 3)).thenReturn(history);
        when(service.getAdminHistory(2, 1, 3)).thenReturn(history);
        var conversations = List.of(mock(ConversaChatGetResponseDTO.class));
        when(service.listConversations(2)).thenReturn(conversations);
        assertSame(history, client.getHistory(1, 3));
        assertSame(sent, client.send(1, message));
        assertSame(unread, client.getUnread(1));
        client.markAsRead(1);
        assertSame(conversations, admin.listConversations(2));
        assertSame(history, admin.getHistory(2, 1, 3));
        assertSame(sent, admin.reply(2, 1, message));
        assertSame(summary, admin.getSummary(2, 1));
        assertSame(unread, admin.getUnread(2));
        admin.markAsRead(2, 1);
        verify(service).markAsReadByClient(1);
        verify(service).markAsReadByAdmin(2, 1);
    }

    @Test
    void adminAccountDelegatesUpdates() {
        var service = mock(ContaAdminService.class);
        var controller = new ContaAdminController(service);
        var company = mock(ContaAdminEmpresaPutRequestDTO.class);
        var address = mock(ContaAdminEnderecoPutRequestDTO.class);
        var password = mock(ContaAdminSegurancaPutRequestDTO.class);
        var result = mock(ContaAdminGetResponseDTO.class);
        when(service.find()).thenReturn(result);
        when(service.updateCompany(company)).thenReturn(result);
        when(service.updateAddress(address)).thenReturn(result);
        assertSame(result, controller.find().getBody());
        assertSame(result, controller.updateCompany(company).getBody());
        assertSame(result, controller.updateAddress(address).getBody());
        assertEquals(204, controller.changePassword(password).getStatusCode().value());
        verify(service).changePassword(password);
    }

    @Test
    void projetoDelegatesCrudAndClientId() {
        var service = mock(ProjetoService.class);
        var mapper = mock(ProjetoMapper.class);
        var controller = new ProjetoController(service, mapper);
        var post = new ProjetoPostRequestDTO(7, "titulo", BigDecimal.TEN, null);
        var put = new ProjetoPutRequestDTO(4, "titulo", BigDecimal.TEN, null);
        var entity = mock(Projeto.class);
        var dto = mock(ProjetoGetResponseDTO.class);
        var page = PageRequest.of(0, 2);
        var entities = new PageImpl<>(List.of(entity));
        var responses = new PageImpl<>(List.of(dto));
        when(service.findAll(page)).thenReturn(entities);
        when(mapper.toProjetoGetResponseDTO(entities)).thenReturn(responses);
        when(service.findById(4)).thenReturn(entity);
        when(mapper.toProjeto(post)).thenReturn(entity);
        when(mapper.toProjeto(put)).thenReturn(entity);
        when(service.save(entity, 7)).thenReturn(entity);
        when(service.update(4, entity)).thenReturn(entity);
        when(mapper.toProjetoGetResponseDTO(entity)).thenReturn(dto);
        assertSame(responses, controller.findAll(page).getBody());
        assertSame(dto, controller.findById(4).getBody());
        assertEquals(201, controller.save(post).getStatusCode().value());
        assertSame(dto, controller.update(4, put).getBody());
        assertEquals(204, controller.delete(4).getStatusCode().value());
        verify(service).save(entity, 7);
        verify(service).update(4, entity);
        verify(service).delete(4);
    }

    @Test
    void rastreabilidadeDelegatesCrudAndProjectListing() {
        var service = mock(RastreabilidadeService.class);
        var mapper = mock(RastreabilidadeMapper.class);
        var controller = new RastreabilidadeController(service, mapper);
        var post = mock(RastreabilidadePostRequestDTO.class);
        var put = mock(RastreabilidadePutRequestDTO.class);
        var entity = mock(Rastreabilidade.class);
        var dto = mock(RastreabilidadeGetResponseDTO.class);
        var page = PageRequest.of(0, 2);
        var entities = new PageImpl<>(List.of(entity));
        var responses = new PageImpl<>(List.of(dto));
        when(service.findAll(page)).thenReturn(entities);
        when(mapper.toRastreabilidadeGetResponseDTO(entities)).thenReturn(responses);
        when(service.listAllByProjeto(7, page)).thenReturn(entities);
        when(mapper.toRastreabilidade(post)).thenReturn(entity);
        when(mapper.toRastreabilidade(put)).thenReturn(entity);
        when(service.save(entity)).thenReturn(entity);
        when(service.update(4, entity)).thenReturn(entity);
        when(mapper.toRastreabilidadeGetResponseDTO(entity)).thenReturn(dto);
        assertSame(responses, controller.findAll(page).getBody());
        assertEquals(201, controller.save(post).getStatusCode().value());
        assertSame(dto, controller.update(4, put).getBody());
        assertEquals(204, controller.delete(4).getStatusCode().value());
        assertEquals(List.of(dto), controller.listAllByProjeto(7, page).getBody().getContent());
        verify(service).save(entity);
        verify(service).update(4, entity);
        verify(service).delete(4);
    }

    @Test
    void referenciaDelegatesCrudAndExports() {
        var service = mock(ReferenciaService.class);
        var pdf = mock(ReferenciaPdfExportService.class);
        var excel = mock(ReferenciaExcelExportService.class);
        var mapper = mock(ReferenciaMapper.class);
        var controller = new ReferenciaController(service, pdf, excel, mapper);
        var post = mock(ReferenciaPostRequestDTO.class);
        var put = mock(ReferenciaPutRequestDTO.class);
        var entity = mock(Referencia.class);
        var dto = mock(ReferenciaGetResponseDTO.class);
        var page = PageRequest.of(0, 2);
        when(service.listAll(page)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toReferencia(post)).thenReturn(entity);
        when(mapper.toReferencia(put)).thenReturn(entity);
        when(service.save(entity)).thenReturn(entity);
        when(service.updateById(4, entity)).thenReturn(entity);
        when(mapper.toReferenciaGetResponseDTO(entity)).thenReturn(dto);
        byte[] bytes = {1, 2};
        when(pdf.exportPdf()).thenReturn(bytes);
        when(excel.exportExcel()).thenReturn(bytes);
        assertEquals(List.of(dto), controller.listAll(page).getBody().getContent());
        assertEquals(201, controller.save(post).getStatusCode().value());
        assertSame(dto, controller.updateById(4, put).getBody());
        assertEquals(204, controller.deleteById(4).getStatusCode().value());
        var pdfResult = controller.exportPdf();
        assertArrayEquals(bytes, pdfResult.getBody());
        assertEquals(MediaType.APPLICATION_PDF, pdfResult.getHeaders().getContentType());
        assertTrue(pdfResult.getHeaders().getFirst("Content-Disposition").contains(".pdf"));
        var excelResult = controller.exportExcel();
        assertArrayEquals(bytes, excelResult.getBody());
        assertTrue(excelResult.getHeaders().getFirst("Content-Disposition").contains(".xlsx"));
        verify(service).save(entity);
        verify(service).updateById(4, entity);
        verify(service).deleteById(4);
    }
}
