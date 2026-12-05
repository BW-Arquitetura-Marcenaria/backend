package br.com.bw.backend.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GoogleTokenEncryptionServiceTest {

    @Test
    void encrypt_and_decrypt_roundtrip() {
        byte[] key = new byte[32];
        for (int i = 0; i < key.length; i++) key[i] = (byte) i;
        String base64 = java.util.Base64.getEncoder().encodeToString(key);

        var svc = new GoogleTokenEncryptionService(base64);

        String original = "some-google-token";
        String encrypted = svc.encrypt(original);
        assertNotNull(encrypted);
        assertNotEquals(original, encrypted);

        String decrypted = svc.decrypt(encrypted);
        assertEquals(original, decrypted);
    }

    @Test
    void constructor_invalid_key_throws() {
        String bad = "short";
        assertThrows(IllegalStateException.class, () -> new GoogleTokenEncryptionService(bad));
    }

    @Test
    void encrypt_invalid_input_throws() {
        byte[] key = new byte[32];
        String base64 = java.util.Base64.getEncoder().encodeToString(key);
        var svc = new GoogleTokenEncryptionService(base64);
        assertThrows(IllegalArgumentException.class, () -> svc.encrypt(""));
    }
}
