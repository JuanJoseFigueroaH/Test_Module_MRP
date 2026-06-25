package com.quanta.mrp.application.controller;

import com.quanta.mrp.application.dto.request.AddMaterialRequest;
import com.quanta.mrp.application.dto.request.CreateProductRequest;
import com.quanta.mrp.application.dto.response.ProductResponse;
import com.quanta.mrp.application.dto.response.ProductionCalculationResponse;
import com.quanta.mrp.config.TestSecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
class ProductionControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    private Long productId;

    @BeforeEach
    void setUp() {
        var product = webTestClient.post()
                .uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateProductRequest("Production Test Product"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(ProductResponse.class)
                .returnResult()
                .getResponseBody();
        
        productId = product.id();

        webTestClient.post()
                .uri("/api/products/" + productId + "/materials")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new AddMaterialRequest("Cuero", new BigDecimal("2")))
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post()
                .uri("/api/products/" + productId + "/materials")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new AddMaterialRequest("Suela", new BigDecimal("1")))
                .exchange()
                .expectStatus().isCreated();
    }

    @Test
    @DisplayName("Should calculate production materials successfully")
    void shouldCalculateProductionMaterialsSuccessfully() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/production/calculate")
                        .queryParam("productId", productId)
                        .queryParam("quantity", 100)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody(ProductionCalculationResponse.class)
                .value(response -> {
                    assert "Production Test Product".equals(response.product());
                    assert response.quantity() == 100;
                    assert response.materials().size() == 2;
                });
    }

    @Test
    @DisplayName("Should return 400 for invalid quantity")
    void shouldReturn400ForInvalidQuantity() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/production/calculate")
                        .queryParam("productId", productId)
                        .queryParam("quantity", 0)
                        .build())
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Should return 404 for non-existent product")
    void shouldReturn404ForNonExistentProduct() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/production/calculate")
                        .queryParam("productId", 99999)
                        .queryParam("quantity", 100)
                        .build())
                .exchange()
                .expectStatus().isNotFound();
    }
}
