package br.com.bw.backend.service;

import br.com.bw.backend.config.ClicksignProperties;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClicksignClientTest {

    @Test
    void addSigner_sends_clicksign_document_and_phone_fields() {
        ObjectMapper mapper = new ObjectMapper();
        RestClient rest = mock(RestClient.class, RETURNS_DEEP_STUBS);
        when(rest.post().uri(anyString()).contentType(any()).accept(any()).body(anyString()).retrieve().body(JsonNode.class))
                .thenReturn(mapper.readTree("{\"data\":{\"id\":\"signer\"}}"));
        ClicksignClient client = new ClicksignClient(new ClicksignProperties(), mapper) {
            @Override
            protected RestClient restClient() {
                return rest;
            }
        };

        assertEquals("signer", client.addSigner("envelope", "Nome Exemplo",
                "nome@example.com", "11987654321", "529.982.247-25"));

        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        verify(rest.post().uri(anyString()).contentType(any()).accept(any()), times(2)).body(body.capture());
        JsonNode attributes = mapper.readTree(body.getValue()).path("data").path("attributes");
        assertEquals("529.982.247-25", attributes.path("documentation").asText());
        assertEquals("11987654321", attributes.path("phone_number").asText());
        assertTrue(attributes.path("has_documentation").asBoolean());
    }

    @Test
    void createEnvelope_and_extractId_success() throws Exception {
        ClicksignProperties props = mock(ClicksignProperties.class);
        when(props.getBaseUrl()).thenReturn("https://api.clicksign.example");
        when(props.getAccessToken()).thenReturn("Bearer tok");

        ObjectMapper objectMapper = new ObjectMapper();

        // response node { data: { id: "env-1" } }
        ObjectNode data = objectMapper.createObjectNode();
        ObjectNode root = objectMapper.createObjectNode();
        data.put("id", "env-1");
        root.set("data", data);

        RestClient restClient = mock(RestClient.class, RETURNS_DEEP_STUBS);
        when(restClient.post().uri(anyString()).contentType(any()).accept(any()).body(anyString()).retrieve().body(JsonNode.class))
                .thenReturn((JsonNode) root);

        ClicksignClient client = new ClicksignClient(props, objectMapper) {
            @Override
            protected RestClient restClient() {
                return restClient;
            }
        };

        String id = client.createEnvelope("nome");
        assertEquals("env-1", id);
    }

    @Test
    void extractId_throws_when_missing() throws Exception {
        ClicksignProperties props = mock(ClicksignProperties.class);
        when(props.getBaseUrl()).thenReturn("https://api.clicksign.example");
        when(props.getAccessToken()).thenReturn("Bearer tok");

        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode root = objectMapper.createObjectNode();
        // no data.id

        RestClient restClient = mock(RestClient.class, RETURNS_DEEP_STUBS);
        when(restClient.post().uri(anyString()).contentType(any()).accept(any()).body(anyString()).retrieve().body(JsonNode.class))
                .thenReturn((JsonNode) root);

        ClicksignClient client = new ClicksignClient(props, objectMapper) {
            @Override
            protected RestClient restClient() {
                return restClient;
            }
        };

        var ex = assertThrows(RuntimeException.class, () -> client.createEnvelope("nome"));
        assertTrue(ex.getMessage().contains("did not return a valid id") || ex.getCause() == null);
    }
}
