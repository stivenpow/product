package com.api.product.infrastructure.web;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    
    @GetMapping
    public Mono<HealthResponse> health() {
        return Mono.just(new HealthResponse("UP", "Application is running"));
    }

    public record HealthResponse(String status, String message) {}
}
