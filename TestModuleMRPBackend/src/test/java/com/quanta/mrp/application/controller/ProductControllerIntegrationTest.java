package com.quanta.mrp.application.controller;

import com.quanta.mrp.application.dto.request.CreateProductRequest;
import com.quanta.mrp.application.dto.response.ProductResponse;
import com.quanta.mrp.config.TestSecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
class ProductControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("Should create product successfully")
    void shouldCreateProductSuccessfully() {
        var request = new CreateProductRequest("Zapato Test");

        webTestClient.post()
                .uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(ProductResponse.class)
                .value(response -> {
                    assert response.id() != null;
                    assert "Zapato Test".equals(response.name());
                });
    }

    @Test
    @DisplayName("Should return 400 for invalid product name")
    void shouldReturn400ForInvalidProductName() {
        var request = new CreateProductRequest("");

        webTestClient.post()
                .uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Should get all products")
    void shouldGetAllProducts() {
        webTestClient.get()
                .uri("/api/products")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(ProductResponse.class);
    }

    @Test
    @DisplayName("Should return 404 for non-existent product")
    void shouldReturn404ForNonExistentProduct() {
        webTestClient.get()
                .uri("/api/products/99999")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("Should delete product successfully")
    void shouldDeleteProductSuccessfully() {
        var request = new CreateProductRequest("Product to Delete");
        
        var createdProduct = webTestClient.post()
                .uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(ProductResponse.class)
                .returnResult()
                .getResponseBody();

        webTestClient.delete()
                .uri("/api/products/" + createdProduct.id())
                .exchange()
                .expectStatus().isNoContent();

        webTestClient.get()
                .uri("/api/products/" + createdProduct.id())
                .exchange()
                .expectStatus().isNotFound();
    }
}
