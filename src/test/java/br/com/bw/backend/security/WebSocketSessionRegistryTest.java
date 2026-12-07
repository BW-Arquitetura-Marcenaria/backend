package br.com.bw.backend.security;

import org.junit.jupiter.api.Test;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebSocketSessionRegistryTest {

    @Test
    @SuppressWarnings("unchecked")
    void closesExpiredSessionsAndKeepsUnexpiredSessions() throws Exception {
        WebSocketSessionRegistry registry = new WebSocketSessionRegistry();
        WebSocketSession expiring = session("expiring");
        WebSocketSession active = session("active");
        WebSocketSession staleWithoutExpiry = session("stale");
        WebSocketSession closeFailure = session("failure");

        registry.registrar(expiring);
        registry.definirExpiracao("expiring", new Date(System.currentTimeMillis() - 1_000));
        registry.registrar(active);
        registry.definirExpiracao("active", new Date(System.currentTimeMillis() + 60_000));
        registry.registrar(staleWithoutExpiry);
        registry.registrar(closeFailure);
        registry.definirExpiracao("missing", new Date());
        registry.definirExpiracao("active", null);

        Field connectionsField = WebSocketSessionRegistry.class.getDeclaredField("conexoes");
        connectionsField.setAccessible(true);
        Map<String, Object> connections = (Map<String, Object>) connectionsField.get(registry);
        Object staleConnection = connections.get("stale");
        Field openedAt = staleConnection.getClass().getDeclaredField("abertaEm");
        openedAt.setAccessible(true);
        openedAt.setLong(staleConnection, 0L);
        openedAt.setLong(connections.get("failure"), 0L);

        doThrow(new IOException("closed already")).when(closeFailure).close(any(CloseStatus.class));
        registry.derrubarVencidas();

        verify(expiring).close(any(CloseStatus.class));
        verify(staleWithoutExpiry).close(any(CloseStatus.class));
        verify(closeFailure).close(any(CloseStatus.class));
        verify(active, never()).close(any(CloseStatus.class));
    }

    private static WebSocketSession session(String id) {
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.getId()).thenReturn(id);
        return session;
    }
}
