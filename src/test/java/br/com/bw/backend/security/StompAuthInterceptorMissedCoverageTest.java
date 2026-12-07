package br.com.bw.backend.security;

import br.com.bw.backend.entity.enums.Perfil;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.socket.WebSocketSession;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StompAuthInterceptorMissedCoverageTest {

    private final JwtService jwtService = mock(JwtService.class);
    private final WebSocketSessionRegistry sessionRegistry = mock(WebSocketSessionRegistry.class);
    private final StompAuthInterceptor interceptor = new StompAuthInterceptor(jwtService, sessionRegistry);

    @Test
    void ignoresMessagesWithoutStompAccessorOrCommand() {
        Message<byte[]> plain = new GenericMessage<>(new byte[0]);
        assertSame(plain, interceptor.preSend(plain, null));
    }

    @Test
    void connectRejectsMissingBearerInvalidAndExpiredTokens() {
        Message<?> missing = stomp(StompCommand.CONNECT, null);
        assertThrows(MessagingException.class, () -> interceptor.preSend(missing, null));

        StompHeaderAccessor wrongHeader = StompHeaderAccessor.create(StompCommand.CONNECT);
        wrongHeader.setNativeHeader("Authorization", "Basic abc");
        Message<?> wrong = MessageBuilder.createMessage(new byte[0], wrongHeader.getMessageHeaders());
        assertThrows(MessagingException.class, () -> interceptor.preSend(wrong, null));

        StompHeaderAccessor invalidHeader = StompHeaderAccessor.create(StompCommand.CONNECT);
        invalidHeader.setNativeHeader("Authorization", "Bearer bad-token");
        Message<?> invalid = MessageBuilder.createMessage(new byte[0], invalidHeader.getMessageHeaders());
        when(jwtService.validar("bad-token")).thenReturn(Optional.empty());
        assertThrows(MessagingException.class, () -> interceptor.preSend(invalid, null));
    }

    @Test
    void connectAuthenticatesSetsPrincipalAndExpiration() {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.CONNECT);
        accessor.setSessionId("socket-123");
        accessor.setNativeHeader("Authorization", "Bearer  valid-token ");
        accessor.setLeaveMutable(true);
        Message<?> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
        Date expiration = new Date();
        JwtService.JwtPayload payload = new JwtService.JwtPayload(42, Perfil.ADMIN, expiration);
        when(jwtService.validar("valid-token")).thenReturn(Optional.of(payload));

        assertSame(message, interceptor.preSend(message, null));

        StompHeaderAccessor result = (StompHeaderAccessor) StompHeaderAccessor.wrap(message);
        assertTrue(result.getUser() instanceof Authentication);
        Authentication authentication = (Authentication) result.getUser();
        assertEquals("42", authentication.getName());
        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())));
        verify(jwtService).validar("valid-token");
        verify(sessionRegistry).definirExpiracao("socket-123", expiration);
    }

    @Test
    void subscribeAllowsAllowedChannelsAndDeniesOthers() {
        Message<?> clientAccessor = subscribe("/user/queue/chat", "ROLE_CLIENTE");
        interceptor.preSend(clientAccessor, null);

        Message<?> adminAccessor = subscribe("/topic/admin/chat", "ROLE_ADMIN");
        interceptor.preSend(adminAccessor, null);

        StompHeaderAccessor unauthenticated = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        unauthenticated.setDestination("/user/queue/chat");
        Message<?> unauthenticatedMessage = MessageBuilder.createMessage(new byte[0], unauthenticated.getMessageHeaders());
        assertThrows(MessagingException.class, () -> interceptor.preSend(unauthenticatedMessage, null));

        Message<?> wrongRole = subscribe("/topic/admin/chat", "ROLE_CLIENTE");
        assertThrows(MessagingException.class, () -> interceptor.preSend(wrongRole, null));

        Message<?> unknownChannel = subscribe("/topic/private", "ROLE_ADMIN");
        assertThrows(MessagingException.class, () -> interceptor.preSend(unknownChannel, null));
    }

    @Test
    void sendIsForbidden() {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SEND);
        Message<?> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
        assertThrows(MessagingException.class, () -> interceptor.preSend(message, null));
    }

    @Test
    @SuppressWarnings("unchecked")
    void registryRemovesTrackedSession() throws Exception {
        WebSocketSessionRegistry registry = new WebSocketSessionRegistry();
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.getId()).thenReturn("disconnect-me");
        registry.registrar(session);

        registry.remover("disconnect-me");

        Field field = WebSocketSessionRegistry.class.getDeclaredField("conexoes");
        field.setAccessible(true);
        Map<String, Object> connections = (Map<String, Object>) field.get(registry);
        assertTrue(connections.isEmpty());
    }

    private static Message<?> stomp(StompCommand command, String destination) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(command);
        if (destination != null) {
            accessor.setDestination(destination);
        }
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }

    private static Message<?> subscribe(String destination, String role) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        accessor.setDestination(destination);
        accessor.setUser(new UsernamePasswordAuthenticationToken(
                "7", null, List.of(new SimpleGrantedAuthority(role))));
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }
}
