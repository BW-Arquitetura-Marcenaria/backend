package br.com.bw.backend.service;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;

class TokenServiceFailureCoverageTest {

    @Test
    void wrapsUnavailableSha256Provider() {
        try (MockedStatic<MessageDigest> digest = mockStatic(MessageDigest.class)) {
            digest.when(() -> MessageDigest.getInstance("SHA-256"))
                    .thenThrow(new NoSuchAlgorithmException("SHA-256 unavailable"));

            IllegalStateException failure = assertThrows(
                    IllegalStateException.class,
                    () -> new TokenService().hash("refresh-token"));

            assertEquals("SHA-256 indisponível", failure.getMessage());
            assertEquals(NoSuchAlgorithmException.class, failure.getCause().getClass());
        }
    }
}
