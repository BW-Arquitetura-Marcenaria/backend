package br.com.bw.backend.service;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import javax.crypto.Cipher;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;

class GoogleTokenEncryptionFailureCoverageTest {

    @Test
    void rejectsDecodedKeysThatAreNotThirtyTwoBytes() {
        String key = Base64.getEncoder().encodeToString(new byte[31]);

        IllegalStateException failure = assertThrows(
                IllegalStateException.class,
                () -> new GoogleTokenEncryptionService(key));

        assertEquals("A chave de criptografia deve conter exatamente 32 bytes.",
                failure.getMessage());
    }

    @Test
    void rejectsNullToken() {
        String key = Base64.getEncoder().encodeToString(new byte[32]);
        GoogleTokenEncryptionService service = new GoogleTokenEncryptionService(key);

        assertThrows(IllegalArgumentException.class, () -> service.encrypt(null));
    }

    @Test
    void wrapsUnavailableCipherAlgorithm() {
        String key = Base64.getEncoder().encodeToString(new byte[32]);
        GoogleTokenEncryptionService service = new GoogleTokenEncryptionService(key);

        try (MockedStatic<Cipher> cipher = mockStatic(Cipher.class)) {
            cipher.when(() -> Cipher.getInstance("AES/GCM/NoPadding"))
                    .thenThrow(new NoSuchAlgorithmException("AES/GCM unavailable"));

            IllegalStateException failure = assertThrows(
                    IllegalStateException.class,
                    () -> service.encrypt("refresh-token"));

            assertEquals("Não foi possível criptografar o token do Google.",
                    failure.getMessage());
            assertEquals(NoSuchAlgorithmException.class, failure.getCause().getClass());
        }
    }
}
