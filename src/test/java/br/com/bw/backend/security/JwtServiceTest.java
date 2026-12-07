package br.com.bw.backend.security;

import br.com.bw.backend.entity.enums.Perfil;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    @Test
    void gerar_and_validar_token() {
        // secret must be at least 32 bytes for HMAC SHA key
        String secret = "01234567890123456789012345678901";
        JwtService jwt = new JwtService(secret, 60);

        String token = jwt.gerar(42, "user@example.com", Perfil.ADMIN);
        assertNotNull(token);

        var opt = jwt.validar(token);
        assertTrue(opt.isPresent());
        var payload = opt.get();

        assertEquals(42, payload.usuarioId());
        assertEquals(Perfil.ADMIN, payload.perfil());
        assertNotNull(payload.expiraEm());

        assertEquals(60 * 60, jwt.getExpiracaoSegundos());

        // invalid token
        assertTrue(jwt.validar("invalid").isEmpty());
    }
}
