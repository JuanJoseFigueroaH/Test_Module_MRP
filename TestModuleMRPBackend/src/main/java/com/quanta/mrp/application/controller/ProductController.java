package com.quanta.mrp.application.controller;

import com.quanta.mrp.application.adapter.ReactiveProductAdapter;
import com.quanta.mrp.application.dto.request.CreateProductRequest;
import com.quanta.mrp.application.dto.response.ErrorResponse;
import com.quanta.mrp.application.dto.response.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Product management endpoints")
public class ProductController {

    private final ReactiveProductAdapter productAdapter;

    public ProductController(ReactiveProductAdapter productAdapter) {
        this.productAdapter = productAdapter;
    }

    private Mono<Long> getCurrentUserId() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(Authentication::getCredentials)
                .cast(Long.class);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new product", description = "Creates a new product in the system")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Product created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Mono<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        return getCurrentUserId()
                .flatMap(userId -> productAdapter.createProduct(request.name(), userId))
                .map(ProductResponse::fromDomain);
    }

    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieves all products from the system")
    @ApiResponse(responseCode = "200", description = "Products retrieved successfully")
    public Flux<ProductResponse> getAllProducts() {
        return getCurrentUserId()
                .flatMapMany(userId -> productAdapter.getAllProducts(userId))
                .map(ProductResponse::fromDomain);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieves a specific product by its ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Product found"),
        @ApiResponse(responseCode = "404", description = "Product not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Mono<ProductResponse> getProductById(@PathVariable Long id) {
        return getCurrentUserId()
                .flatMap(userId -> productAdapter.getProductById(id, userId))
                .map(ProductResponse::fromDomain);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete product", description = "Deletes a product by its ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Mono<Void> deleteProduct(@PathVariable Long id) {
        return getCurrentUserId()
                .flatMap(userId -> productAdapter.deleteProduct(id, userId));
    }
}
