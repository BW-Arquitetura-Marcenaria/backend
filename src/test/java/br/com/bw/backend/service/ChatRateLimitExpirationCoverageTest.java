package br.com.bw.backend.service;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Deque;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatRateLimitExpirationCoverageTest {

    @Test
    @SuppressWarnings("unchecked")
    void removesExpiredEntriesBeforeApplyingTheLimit() throws Exception {
        ChatRateLimitService service = new ChatRateLimitService(1);
        Field entriesField = ChatRateLimitService.class.getDeclaredField("envios");
        entriesField.setAccessible(true);
        Map<Integer, Deque<Long>> entries = (Map<Integer, Deque<Long>>) entriesField.get(service);
        Deque<Long> sends = new java.util.ArrayDeque<>();
        sends.addLast(System.currentTimeMillis() - 60_001);
        entries.put(31, sends);

        service.validate(31);

        assertEquals(1, sends.size());
        assertEquals(1, entries.size());
    }
}
