package br.com.bw.backend.service;

import br.com.bw.backend.config.ClicksignProperties;
import br.com.bw.backend.exception.ClicksignIntegrationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ClicksignClientCoverageTest {
    @Test
    void buildsAllRequests() {
        ClicksignProperties properties = mock(ClicksignProperties.class);
        when(properties.getAuthMethod()).thenReturn("email");
        ObjectMapper mapper = new ObjectMapper();
        JsonNode response = mapper.readTree("{\"data\":{\"id\":\"id\"}}");
        RestClient rest = mock(RestClient.class, RETURNS_DEEP_STUBS);
        when(rest.post().uri(anyString()).contentType(any()).accept(any()).body(anyString()).retrieve().body(JsonNode.class))
                .thenReturn(response);
        when(rest.patch().uri(anyString()).contentType(any()).accept(any()).body(anyString()).retrieve().body(JsonNode.class))
                .thenReturn(response);
        clearInvocations(rest);
        ClicksignClient client = new ClicksignClient(properties, mapper) {
            @Override protected RestClient restClient() { return rest; }
        };
        assertEquals("id", client.addDocument("env", "contract.pdf", "base64"));
        assertEquals("id", client.addSigner("env", "Name", "mail@example.com", "phone", "cpf"));
        assertEquals("id", client.addSigner("env", "Name", "mail@example.com", null, null));
        client.addQualificationRequirement("env", "doc", "signer");
        client.addAuthenticationRequirement("env", "doc", "signer");
        client.activateEnvelope("env");
        client.notifyEnvelope("env");
        verify(rest, times(6)).post();
        verify(rest).patch();
    }

    @Test
    void wrapsHttpAndOtherErrorsAndBuildsClient() {
        ClicksignProperties properties = mock(ClicksignProperties.class);
        when(properties.getBaseUrl()).thenReturn("https://example.test");
        when(properties.getAccessToken()).thenReturn("token");
        ClicksignClient real = new ClicksignClient(properties, new ObjectMapper());
        assertNotNull(real.restClient());
        RestClient rest = mock(RestClient.class, RETURNS_DEEP_STUBS);
        ClicksignClient client = new ClicksignClient(properties, new ObjectMapper()) {
            @Override protected RestClient restClient() { return rest; }
        };
        when(rest.post().uri(anyString()).contentType(any()).accept(any()).body(anyString()).retrieve().body(JsonNode.class))
                .thenThrow(new RestClientResponseException("bad", HttpStatus.BAD_REQUEST.value(), "bad", null, null, null))
                .thenThrow(new IllegalStateException("offline"));
        assertTrue(assertThrows(ClicksignIntegrationException.class, () -> client.createEnvelope("name")).getMessage().contains("status"));
        assertTrue(assertThrows(ClicksignIntegrationException.class, () -> client.createEnvelope("name")).getMessage().contains("Failed to create envelope"));
        when(rest.patch().uri(anyString()).contentType(any()).accept(any()).body(anyString()).retrieve().body(JsonNode.class))
                .thenThrow(new IllegalStateException("offline"));
        assertThrows(ClicksignIntegrationException.class, () -> client.activateEnvelope("env"));
    }
}
