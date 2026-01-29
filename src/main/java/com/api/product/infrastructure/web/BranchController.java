package com.api.product.infrastructure.web;

import com.api.product.domain.model.Branch;
import com.api.product.application.service.BranchService;
import com.api.product.application.dto.CreateBranchRequest;
import com.api.product.application.dto.UpdateBranchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises/{franchiseId}/branches")
@RequiredArgsConstructor
public class BranchController {
    
    private final BranchService branchService;

    @PostMapping
    public Mono<ResponseEntity<Branch>> createBranch(
            @PathVariable String franchiseId,
            @Valid @RequestBody CreateBranchRequest request) {
        return branchService.createBranch(franchiseId, request.getName())
            .map(branch -> ResponseEntity.status(HttpStatus.CREATED).body(branch))
            .onErrorReturn(ResponseEntity.badRequest().build());
    }

    @GetMapping("/{branchId}")
    public Mono<ResponseEntity<Branch>> getBranchById(@PathVariable String branchId) {
        return branchService.getBranchById(branchId)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Flux<Branch> getBranchesByFranchiseId(@PathVariable String franchiseId) {
        return branchService.getBranchesByFranchiseId(franchiseId);
    }

    @PutMapping("/{branchId}")
    public Mono<ResponseEntity<Branch>> updateBranchName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody UpdateBranchRequest request) {
        return branchService.updateBranchName(branchId, request.getName())
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{branchId}")
    public Mono<ResponseEntity<Void>> deleteBranch(
            @PathVariable String franchiseId,
            @PathVariable String branchId) {
        return branchService.deleteBranch(franchiseId, branchId)
            .then(Mono.just(ResponseEntity.noContent().<Void>build()))
            .onErrorReturn(ResponseEntity.notFound().build());
    }
}
