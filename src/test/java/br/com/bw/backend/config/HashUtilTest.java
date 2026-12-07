package br.com.bw.backend.config;

import org.junit.jupiter.api.Test;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;

class HashUtilTest {

    @Test
    void sha256ReturnsHexEncodedDigest() {
        assertEquals("9f86d081884c7d659a2feaa0c55ad015"
                        + "a3bf4f1b2b0b822cd15d6c15b0f00a08",
                HashUtil.sha256("test"));
    }

    @Test
    void sha256WrapsUnavailableAlgorithm() throws Exception {
        try (var digest = mockStatic(MessageDigest.class)) {
            digest.when(() -> MessageDigest.getInstance("SHA-256"))
                    .thenThrow(new NoSuchAlgorithmException("unavailable"));

            IllegalStateException failure = assertThrows(
                    IllegalStateException.class, () -> HashUtil.sha256("test"));

            assertEquals(NoSuchAlgorithmException.class, failure.getCause().getClass());
        }
    }
}
