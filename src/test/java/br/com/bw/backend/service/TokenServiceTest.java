package br.com.bw.backend.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    @Test
    void generate_and_hash() {
        var service = new TokenService();

        String a = service.generate();
        String b = service.generate();

        assertNotNull(a);
        assertNotNull(b);
        assertNotEquals(a, b);
        // URL safe base64 without padding: letters, digits, '-' and '_'
        assertTrue(a.matches("[A-Za-z0-9_-]+"));

        // known SHA-256 of "abc"
        String expected = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
        assertEquals(expected, service.hash("abc"));
    }
}
