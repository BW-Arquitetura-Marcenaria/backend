package br.com.bw.backend.controller;

import br.com.bw.backend.entity.enums.Perfil;
import br.com.bw.backend.security.JwtService;
import br.com.bw.backend.service.AssinaturaContratoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:multiparttest;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.mail.host=localhost",
        "spring.mail.username=test",
        "spring.mail.password=test",
        "integracoes.google.calendar.client-id=test",
        "integracoes.google.calendar.client-secret=test",
        "integracoes.google.calendar.encryption-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "app.integracao.api-key=test-api-key",
        "app.n8n.api-key=test-api-key",
        "app.mail.from=test@example.com",
        "app.jwt.secret=test-secret-test-secret-test-secret-test-secret"
})
@ActiveProfiles("test")
class AssinaturaMultipartIntegrationTest {
    @LocalServerPort
    private int port;
    @Autowired
    private JwtService jwtService;
    @MockitoBean
    private AssinaturaContratoService service;

    @Test
    void acceptsFileAboveOneMegabyte() throws Exception {
        HttpResponse<String> response = sendFile(1024 * 1024 + 1);
        assertEquals(201, response.statusCode(), response.body());
        verify(service).sendForSignature(eq(1), any(), any());
    }

    @Test
    void acceptsFileAtTenMegabyteLimit() throws Exception {
        HttpResponse<String> response = sendFile(10 * 1024 * 1024);
        assertEquals(201, response.statusCode(), response.body());
        verify(service).sendForSignature(eq(1), any(), any());
    }

    @Test
    void rejectsFileAboveTenMegabytes() throws Exception {
        HttpResponse<String> response = sendFile(10 * 1024 * 1024 + 1);
        assertEquals(413, response.statusCode(), response.body());
        assertTrue(response.body().contains("excede o limite"), response.body());
        verifyNoInteractions(service);
    }

    private HttpResponse<String> sendFile(int size) throws Exception {
        String boundary = "assinatura-boundary";
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(("--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"arquivo\"; filename=\"contrato.pdf\"\r\n"
                + "Content-Type: application/pdf\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        body.write(new byte[size]);
        body.write(("\r\n--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"signatarios\"\r\n"
                + "Content-Type: application/json\r\n\r\n"
                + "[{\"nome\":\"Nome Exemplo\",\"email\":\"nome@example.com\"}]\r\n"
                + "--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder(URI.create(
                        "http://localhost:" + port + "/v1/projetos/1/assinaturas"))
                .header("Authorization", "Bearer " + jwtService.gerar(1, "admin@example.com", Perfil.ADMIN))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }
}
