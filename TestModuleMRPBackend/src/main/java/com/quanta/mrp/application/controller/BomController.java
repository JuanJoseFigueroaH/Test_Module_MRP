package com.quanta.mrp.application.controller;

import com.quanta.mrp.application.adapter.ReactiveBomAdapter;
import com.quanta.mrp.application.dto.request.AddMaterialRequest;
import com.quanta.mrp.application.dto.response.BomItemResponse;
import com.quanta.mrp.application.dto.response.ErrorResponse;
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
@RequestMapping("/api/products/{productId}/materials")
@Tag(name = "Bill of Materials", description = "BOM management endpoints")
public class BomController {

    private final ReactiveBomAdapter bomAdapter;

    public BomController(ReactiveBomAdapter bomAdapter) {
        this.bomAdapter = bomAdapter;
    }

    private Mono<Long> getCurrentUserId() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(Authentication::getCredentials)
                .cast(Long.class);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add material to BOM", description = "Adds a material to the product's Bill of Materials")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Material added successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Product not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Mono<BomItemResponse> addMaterialToProduct(
            @PathVariable Long productId,
            @Valid @RequestBody AddMaterialRequest request) {
        return getCurrentUserId()
                .flatMap(userId -> bomAdapter.addMaterialToProduct(productId, request.material(), request.quantity(), userId))
                .map(BomItemResponse::fromDomain);
    }

    @GetMapping
    @Operation(summary = "Get BOM items", description = "Retrieves all materials in the product's BOM")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "BOM items retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Flux<BomItemResponse> getBomItems(@PathVariable Long productId) {
        return getCurrentUserId()
                .flatMapMany(userId -> bomAdapter.getBomItemsByProductId(productId, userId))
                .map(BomItemResponse::fromDomain);
    }

    @DeleteMapping("/{bomItemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete BOM item", description = "Removes a material from the product's BOM")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "BOM item deleted successfully"),
        @ApiResponse(responseCode = "404", description = "BOM item not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Mono<Void> deleteBomItem(@PathVariable Long productId, @PathVariable Long bomItemId) {
        return getCurrentUserId()
                .flatMap(userId -> bomAdapter.deleteBomItem(bomItemId, productId, userId));
    }
}
