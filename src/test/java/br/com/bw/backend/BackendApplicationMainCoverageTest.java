package br.com.bw.backend;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class BackendApplicationMainCoverageTest {

    @Test
    void mainDelegatesApplicationStartupWithProvidedArguments() {
        String[] args = {"--spring.main.web-application-type=none"};

        try (MockedStatic<SpringApplication> springApplication =
                     mockStatic(SpringApplication.class)) {
            BackendApplication.main(args);

            springApplication.verify(() -> SpringApplication.run(BackendApplication.class, args));
        }
    }
}
