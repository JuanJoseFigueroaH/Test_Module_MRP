package com.quanta.mrp.application.controller;

import com.quanta.mrp.application.adapter.ReactiveProductionAdapter;
import com.quanta.mrp.application.dto.response.ErrorResponse;
import com.quanta.mrp.application.dto.response.ProductionCalculationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/production")
@Tag(name = "Production", description = "Production calculation endpoints")
public class ProductionController {

    private final ReactiveProductionAdapter productionAdapter;

    public ProductionController(ReactiveProductionAdapter productionAdapter) {
        this.productionAdapter = productionAdapter;
    }

    @GetMapping("/calculate")
    @Operation(summary = "Calculate materials for production", 
               description = "Calculates the required materials for a given production quantity")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Calculation successful"),
        @ApiResponse(responseCode = "400", description = "Invalid quantity",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Product not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Mono<ProductionCalculationResponse> calculateMaterials(
            @Parameter(description = "Product ID", example = "1") @RequestParam Long productId,
            @Parameter(description = "Production quantity", example = "100") @RequestParam int quantity,
            Authentication authentication) {
        Long userId = (Long) authentication.getCredentials();
        return productionAdapter.calculateMaterialsForProduction(productId, quantity, userId)
                .map(ProductionCalculationResponse::fromDomain);
    }
}
