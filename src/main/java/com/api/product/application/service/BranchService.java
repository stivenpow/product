package com.api.product.application.service;

import com.api.product.domain.model.Branch;
import com.api.product.domain.repository.BranchRepository;
import com.api.product.domain.repository.FranchiseRepository;
import com.api.product.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class BranchService {
    
    private final BranchRepository branchRepository;
    private final FranchiseRepository franchiseRepository;
    private final ProductRepository productRepository;

    public Mono<Branch> createBranch(String franchiseId, String name) {
        return franchiseRepository.findById(franchiseId)
            .flatMap(franchise -> {
                Branch branch = Branch.builder()
                    .name(name)
                    .franchiseId(franchiseId)
                    .build();
                return branchRepository.save(branch)
                    .flatMap(savedBranch -> {
                        franchise.getBranchIds().add(savedBranch.getId());
                        return franchiseRepository.save(franchise)
                            .thenReturn(savedBranch);
                    });
            });
    }

    public Mono<Branch> getBranchById(String id) {
        return branchRepository.findById(id);
    }

    public Flux<Branch> getBranchesByFranchiseId(String franchiseId) {
        return branchRepository.findByFranchiseId(franchiseId);
    }

    public Mono<Branch> updateBranchName(String id, String newName) {
        return branchRepository.findById(id)
            .flatMap(branch -> {
                branch.setName(newName);
                return branchRepository.save(branch);
            });
    }

    public Mono<Void> deleteBranch(String franchiseId, String branchId) {
        return branchRepository.findById(branchId)
            .flatMap(branch -> productRepository.deleteByBranchId(branchId)
                .then(branchRepository.deleteById(branchId)))
            .then(franchiseRepository.findById(franchiseId))
            .flatMap(franchise -> {
                franchise.getBranchIds().remove(branchId);
                return franchiseRepository.save(franchise);
            })
            .then();
    }
}
