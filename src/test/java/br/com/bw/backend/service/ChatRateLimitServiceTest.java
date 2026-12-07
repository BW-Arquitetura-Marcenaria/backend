package br.com.bw.backend.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class ChatRateLimitServiceTest {

    @Test
    void allows_until_limit_and_throws_when_exceeded() {
        ChatRateLimitService svc = new ChatRateLimitService(2);

        // first two calls should pass
        svc.validate(1);
        svc.validate(1);

        // third call within the window should throw
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> svc.validate(1));
        assertEquals(429, ex.getStatusCode().value());
    }
}
