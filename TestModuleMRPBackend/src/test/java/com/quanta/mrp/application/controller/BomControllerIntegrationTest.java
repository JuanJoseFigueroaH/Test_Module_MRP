package com.quanta.mrp.application.controller;

import com.quanta.mrp.application.dto.request.AddMaterialRequest;
import com.quanta.mrp.application.dto.request.CreateProductRequest;
import com.quanta.mrp.application.dto.response.BomItemResponse;
import com.quanta.mrp.application.dto.response.ProductResponse;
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
class BomControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    private Long productId;

    @BeforeEach
    void setUp() {
        var request = new CreateProductRequest("BOM Test Product");
        
        var product = webTestClient.post()
                .uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(ProductResponse.class)
                .returnResult()
                .getResponseBody();
        
        productId = product.id();
    }

    @Test
    @DisplayName("Should add material to BOM successfully")
    void shouldAddMaterialToBomSuccessfully() {
        var request = new AddMaterialRequest("Cuero", new BigDecimal("2.5"));

        webTestClient.post()
                .uri("/api/products/" + productId + "/materials")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(BomItemResponse.class)
                .value(response -> {
                    assert response.id() != null;
                    assert "Cuero".equals(response.material());
                    assert response.quantity().compareTo(new BigDecimal("2.5")) == 0;
                });
    }

    @Test
    @DisplayName("Should return 400 for invalid quantity")
    void shouldReturn400ForInvalidQuantity() {
        var request = new AddMaterialRequest("Cuero", new BigDecimal("-1"));

        webTestClient.post()
                .uri("/api/products/" + productId + "/materials")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Should return 404 when adding material to non-existent product")
    void shouldReturn404WhenAddingMaterialToNonExistentProduct() {
        var request = new AddMaterialRequest("Cuero", new BigDecimal("2"));

        webTestClient.post()
                .uri("/api/products/99999/materials")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("Should get BOM items for product")
    void shouldGetBomItemsForProduct() {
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

        webTestClient.get()
                .uri("/api/products/" + productId + "/materials")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(BomItemResponse.class)
                .hasSize(2);
    }

    @Test
    @DisplayName("Should delete BOM item successfully")
    void shouldDeleteBomItemSuccessfully() {
        var bomItem = webTestClient.post()
                .uri("/api/products/" + productId + "/materials")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new AddMaterialRequest("Material to Delete", new BigDecimal("1")))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(BomItemResponse.class)
                .returnResult()
                .getResponseBody();

        webTestClient.delete()
                .uri("/api/products/" + productId + "/materials/" + bomItem.id())
                .exchange()
                .expectStatus().isNoContent();
    }
}
