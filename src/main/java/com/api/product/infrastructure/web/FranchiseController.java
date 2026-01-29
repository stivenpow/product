package com.api.product.infrastructure.web;

import com.api.product.domain.model.Franchise;
import com.api.product.application.service.FranchiseService;
import com.api.product.application.dto.CreateFranchiseRequest;
import com.api.product.application.dto.UpdateFranchiseRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises")
@RequiredArgsConstructor
public class FranchiseController {
    
    private final FranchiseService franchiseService;

    @PostMapping
    public Mono<ResponseEntity<Franchise>> createFranchise(@Valid @RequestBody CreateFranchiseRequest request) {
        return franchiseService.createFranchise(request.getName())
            .map(franchise -> ResponseEntity.status(HttpStatus.CREATED).body(franchise));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Franchise>> getFranchiseById(@PathVariable String id) {
        return franchiseService.getFranchiseById(id)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Flux<Franchise> getAllFranchises() {
        return franchiseService.getAllFranchises();
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<Franchise>> updateFranchiseName(
            @PathVariable String id,
            @Valid @RequestBody UpdateFranchiseRequest request) {
        return franchiseService.updateFranchiseName(id, request.getName())
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteFranchise(@PathVariable String id) {
        return franchiseService.deleteFranchise(id)
            .then(Mono.just(ResponseEntity.noContent().<Void>build()))
            .onErrorReturn(ResponseEntity.notFound().build());
    }
}
