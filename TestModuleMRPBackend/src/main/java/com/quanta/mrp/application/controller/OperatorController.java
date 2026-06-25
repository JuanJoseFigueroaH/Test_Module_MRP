package com.quanta.mrp.application.controller;

import com.quanta.mrp.application.adapter.ReactiveOperatorAdapter;
import com.quanta.mrp.application.dto.response.ErrorResponse;
import com.quanta.mrp.application.dto.response.OperatorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/operators")
@Tag(name = "Operators", description = "Operator management endpoints (external API)")
public class OperatorController {

    private final ReactiveOperatorAdapter operatorAdapter;

    public OperatorController(ReactiveOperatorAdapter operatorAdapter) {
        this.operatorAdapter = operatorAdapter;
    }

    @GetMapping
    @Operation(summary = "Get all operators", 
               description = "Retrieves all operators from the external JSONPlaceholder API")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operators retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "External API error",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Flux<OperatorResponse> getAllOperators() {
        return operatorAdapter.getAllOperators()
                .map(OperatorResponse::fromDomain);
    }
}
