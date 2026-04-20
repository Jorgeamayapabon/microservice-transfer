package com.transfer.microservice.infrastructure.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.EntityExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TransferenciaIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("transfer_db")
            .withUsername("postgres")
            .withPassword("postgres");

    @LocalServerPort
    int port;

    @Autowired
    private WebTestClient webTestClient;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () -> "r2dbc:postgresql://%s:%d/%s"
                .formatted(postgres.getHost(), postgres.getFirstMappedPort(), postgres.getDatabaseName()));
        registry.add("spring.r2dbc.username", postgres::getUsername);
        registry.add("spring.r2dbc.password", postgres::getPassword);
        registry.add("spring.flyway.url", postgres::getJdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
    }

    @Test
    void shouldCreateRejectAndBlockModificationOfRejectedTransferencia() {
        EntityExchangeResult<Map> createResult = webTestClient.post()
                .uri("http://localhost:" + port + "/transferencias")
                .bodyValue(Map.of(
                        "origen", "CuentaA",
                        "destino", "CuentaB",
                        "monto", 100.0,
                        "moneda", "USD"
                ))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(Map.class)
                .returnResult();
        String id = String.valueOf(createResult.getResponseBody().get("id"));

        webTestClient.patch()
                .uri("http://localhost:" + port + "/transferencias/" + id + "/rechazar")
                .bodyValue(Map.of("motivoRechazo", "Fondos insuficientes"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.estado").isEqualTo("RECHAZADA");

        webTestClient.put()
                .uri("http://localhost:" + port + "/transferencias/" + id)
                .bodyValue(Map.of(
                        "origen", "CuentaX",
                        "destino", "CuentaY",
                        "monto", 200.0,
                        "moneda", "EUR"
                ))
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT);
    }
}
