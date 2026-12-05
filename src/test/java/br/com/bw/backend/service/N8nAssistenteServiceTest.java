package br.com.bw.backend.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class N8nAssistenteServiceTest {

    @Test
    void send_throws_when_restclient_fails() throws Exception {
        N8nAssistenteService svc = new N8nAssistenteService();

        RestClient mockClient = mock(RestClient.class);
        // set private field restClient via reflection
        Field f = N8nAssistenteService.class.getDeclaredField("restClient");
        f.setAccessible(true);
        f.set(svc, mockClient);

        // simulate exception on post
        when(mockClient.post()).thenThrow(new RestClientResponseException("fail", 500, "err", null, null, null));

        assertThrows(ResponseStatusException.class, () -> svc.send(1, "n", "e", "m"));
    }
}
