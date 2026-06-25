package com.quanta.mrp.application.controller;

import com.quanta.mrp.application.dto.request.LoginRequest;
import com.quanta.mrp.application.dto.request.RegisterRequest;
import com.quanta.mrp.application.dto.response.AuthResponse;
import com.quanta.mrp.application.dto.response.ErrorResponse;
import com.quanta.mrp.domain.port.in.AuthUseCase;
import com.quanta.mrp.infrastructure.security.JwtService;
import com.quanta.mrp.infrastructure.security.RateLimitingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Endpoints de autenticación y registro")
public class AuthController {

    private static final String JWT_COOKIE_NAME = "jwt_token";
    private static final int COOKIE_MAX_AGE_HOURS = 24;

    private final AuthUseCase authUseCase;
    private final JwtService jwtService;
    private final RateLimitingService rateLimitingService;

    public AuthController(AuthUseCase authUseCase, JwtService jwtService, RateLimitingService rateLimitingService) {
        this.authUseCase = authUseCase;
        this.jwtService = jwtService;
        this.rateLimitingService = rateLimitingService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar usuario", description = "Crea una nueva cuenta de usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario registrado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "El usuario ya existe",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Mono<AuthResponse> register(@Valid @RequestBody RegisterRequest request, ServerHttpResponse response) {
        return authUseCase.register(request.email(), request.password(), request.name())
                .map(user -> {
                    String token = jwtService.generateToken(user.getEmail(), user.getRole(), user.getName(), user.getId());
                    setJwtCookie(response, token);
                    return new AuthResponse(token, user.getEmail(), user.getName(), user.getRole());
                });
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica un usuario y devuelve un token JWT")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Autenticación exitosa"),
        @ApiResponse(responseCode = "401", description = "Credenciales inválidas",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "429", description = "Demasiados intentos, intente más tarde",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Mono<AuthResponse> login(@Valid @RequestBody LoginRequest request, 
                                     ServerHttpRequest httpRequest,
                                     ServerHttpResponse response) {
        String clientIp = getClientIp(httpRequest);
        
        if (!rateLimitingService.tryConsume(clientIp)) {
            return Mono.error(new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, 
                    "Demasiados intentos de inicio de sesión. Intente de nuevo en 1 minuto."));
        }
        
        return authUseCase.authenticate(request.email(), request.password())
                .map(user -> {
                    String token = jwtService.generateToken(user.getEmail(), user.getRole(), user.getName(), user.getId());
                    setJwtCookie(response, token);
                    return new AuthResponse(token, user.getEmail(), user.getName(), user.getRole());
                });
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión", description = "Elimina la cookie de autenticación")
    @ApiResponse(responseCode = "200", description = "Sesión cerrada exitosamente")
    public Mono<Void> logout(ServerHttpResponse response) {
        ResponseCookie cookie = ResponseCookie.from(JWT_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();
        response.addCookie(cookie);
        return Mono.empty();
    }

    private void setJwtCookie(ServerHttpResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from(JWT_COOKIE_NAME, token)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(Duration.ofHours(COOKIE_MAX_AGE_HOURS))
                .sameSite("Strict")
                .build();
        response.addCookie(cookie);
    }

    private String getClientIp(ServerHttpRequest request) {
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddress() != null ? 
                request.getRemoteAddress().getAddress().getHostAddress() : "unknown";
    }
}
