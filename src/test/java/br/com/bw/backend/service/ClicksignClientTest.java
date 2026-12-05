package br.com.bw.backend.service;

import br.com.bw.backend.config.ClicksignProperties;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClicksignClientTest {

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
