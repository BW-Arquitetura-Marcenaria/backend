package br.com.bw.backend.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class N8nAssistenteServiceCoverageTest {

    @Test
    void initializesRestClientWithConfiguredTimeout() {
        var service = new N8nAssistenteService();
        ReflectionTestUtils.setField(service, "timeoutSegundos", 3L);

        service.init();

        assertNotNull(ReflectionTestUtils.getField(service, "restClient"));
    }

    @Test
    void postsAuthenticatedRequestAndReturnsAssistantResponse() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var service = serviceWith(builder.build());
        server.expect(requestTo("https://n8n.example/webhook"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Api-Key", "secret"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {"usuarioId":31,"mensagem":"Ajuda","nome":"Ana","email":"ana@example.com"}
                        """))
                .andRespond(withSuccess("""
                        {"resposta":"Olá!","concluido":true}
                        """, MediaType.APPLICATION_JSON));

        var answer = service.send(31, "Ana", "ana@example.com", "Ajuda");

        assertEquals("Olá!", answer.resposta());
        assertTrue(answer.concluido());
        server.verify();
    }

    @Test
    void rejectsBlankOrMissingResponseAndMapsHttpFailureToBadGateway() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var service = serviceWith(builder.build());
        server.expect(requestTo("https://n8n.example/webhook"))
                .andRespond(withSuccess("""
                        {"resposta":"  ","concluido":false}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://n8n.example/webhook"))
                .andRespond(withSuccess("""
                        {"concluido":false}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://n8n.example/webhook"))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));
        assertEquals(502, assertThrows(ResponseStatusException.class,
                () -> service.send(1, "A", "a@example.com", "Oi")).getStatusCode().value());
        assertEquals(502, assertThrows(ResponseStatusException.class,
                () -> service.send(1, "A", "a@example.com", "Oi")).getStatusCode().value());
        assertEquals(502, assertThrows(ResponseStatusException.class,
                () -> service.send(1, "A", "a@example.com", "Oi")).getStatusCode().value());
        server.verify();

        var failingBuilder = RestClient.builder();
        var failingServer = MockRestServiceServer.bindTo(failingBuilder).build();
        var failingService = serviceWith(failingBuilder.build());
        failingServer.expect(requestTo("https://n8n.example/webhook"))
                .andRespond(withServerError());
        assertEquals(502, assertThrows(ResponseStatusException.class,
                () -> failingService.send(2, "B", "b@example.com", "Oi")).getStatusCode().value());
        failingServer.verify();
    }

    private static N8nAssistenteService serviceWith(RestClient client) {
        var service = new N8nAssistenteService();
        ReflectionTestUtils.setField(service, "webhookUrl", "https://n8n.example/webhook");
        ReflectionTestUtils.setField(service, "apiKey", "secret");
        ReflectionTestUtils.setField(service, "restClient", client);
        return service;
    }
}
