package br.com.bw.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:bwtest;MODE=MySQL;DB_CLOSE_DELAY=-1",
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
class BackendApplicationTests {

    @Test
    void contextLoads() {
    }

}
