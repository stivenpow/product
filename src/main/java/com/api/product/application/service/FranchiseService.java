package com.api.product.application.service;

import com.api.product.domain.model.Franchise;
import com.api.product.domain.repository.FranchiseRepository;
import com.api.product.domain.repository.BranchRepository;
import com.api.product.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class FranchiseService {
    
    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;

    public Mono<Franchise> createFranchise(String name) {
        return Mono.fromCallable(() -> Franchise.builder()
                .name(name)
                .build())
            .flatMap(franchiseRepository::save);
    }

    public Mono<Franchise> getFranchiseById(String id) {
        return franchiseRepository.findById(id);
    }

    public Flux<Franchise> getAllFranchises() {
        return franchiseRepository.findAll();
    }

    public Mono<Franchise> updateFranchiseName(String id, String newName) {
        return franchiseRepository.findById(id)
            .flatMap(franchise -> {
                franchise.setName(newName);
                return franchiseRepository.save(franchise);
            });
    }

    public Mono<Void> deleteFranchise(String id) {
        return franchiseRepository.findById(id)
            .flatMapMany(franchise -> branchRepository.findByFranchiseId(id))
            .map(branch -> branch.getId())
            .collectList()
            .flatMapMany(branchIds -> Flux.fromIterable(branchIds)
                .flatMap(branchId -> productRepository.deleteByBranchId(branchId)))
            .then(branchRepository.deleteByFranchiseId(id))
            .then(franchiseRepository.deleteById(id));
    }
}
