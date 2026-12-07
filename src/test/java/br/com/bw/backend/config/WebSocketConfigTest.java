package br.com.bw.backend.config;

import br.com.bw.backend.security.StompAuthInterceptor;
import br.com.bw.backend.security.WebSocketSessionRegistry;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;
import org.springframework.web.socket.handler.WebSocketHandlerDecoratorFactory;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebSocketConfigTest {
    @Test
    void decoratorRegistersAndRemovesSessionsAndDelegatesLifecycle() throws Exception {
        WebSocketSessionRegistry registry = mock(WebSocketSessionRegistry.class);
        WebSocketConfig config = new WebSocketConfig(mock(StompAuthInterceptor.class), registry);
        WebSocketTransportRegistration registration = mock(WebSocketTransportRegistration.class);
        config.configureWebSocketTransport(registration);
        WebSocketHandler delegate = mock(WebSocketHandler.class);
        ArgumentCaptor<WebSocketHandlerDecoratorFactory> factory =
                ArgumentCaptor.forClass(WebSocketHandlerDecoratorFactory.class);
        verify(registration).addDecoratorFactory(factory.capture());
        WebSocketHandler handler = factory.getValue().decorate(delegate);
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.getId()).thenReturn("session-id");

        handler.afterConnectionEstablished(session);
        verify(registry).registrar(session);
        verify(delegate).afterConnectionEstablished(session);
        handler.afterConnectionClosed(session, CloseStatus.NORMAL);
        verify(registry).remover("session-id");
        verify(delegate).afterConnectionClosed(session, CloseStatus.NORMAL);
    }
}
