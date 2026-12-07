package br.com.bw.backend.service;

import br.com.bw.backend.config.ClicksignProperties;
import br.com.bw.backend.exception.ClicksignIntegrationException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ClicksignClientSerializationCoverageTest {

    @Test
    void wrapsSerializationFailuresForPostAndPatchRequests() throws Exception {
        ObjectMapper realMapper = new ObjectMapper();
        ObjectMapper mapper = mock(ObjectMapper.class);
        when(mapper.createObjectNode()).thenAnswer(call -> realMapper.createObjectNode());
        when(mapper.writeValueAsString(any(ObjectNode.class)))
                .thenThrow(new IllegalStateException("serialization failed"));

        ClicksignClient client = new ClicksignClient(mock(ClicksignProperties.class), mapper);

        ClicksignIntegrationException postFailure = assertThrows(
                ClicksignIntegrationException.class, () -> client.createEnvelope("Contract"));
        assertEquals("Failed to serialize or send request to Clicksign", postFailure.getMessage());
        assertEquals("serialization failed", postFailure.getCause().getMessage());

        ClicksignIntegrationException patchFailure = assertThrows(
                ClicksignIntegrationException.class, () -> client.activateEnvelope("env-1"));
        assertEquals("Failed to serialize or send request to Clicksign", patchFailure.getMessage());
        assertEquals("serialization failed", patchFailure.getCause().getMessage());
        verify(mapper, times(2)).writeValueAsString(any(ObjectNode.class));
    }
}
