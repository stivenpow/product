package com.api.product.application.service;

import com.api.product.domain.model.Branch;
import com.api.product.domain.model.Franchise;
import com.api.product.domain.repository.BranchRepository;
import com.api.product.domain.repository.FranchiseRepository;
import com.api.product.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BranchServiceTest {
    
    @Mock
    private BranchRepository branchRepository;
    
    @Mock
    private FranchiseRepository franchiseRepository;
    
    @Mock
    private ProductRepository productRepository;
    
    private BranchService branchService;

    @BeforeEach
    void setUp() {
        branchService = new BranchService(branchRepository, franchiseRepository, productRepository);
    }

    @Test
    void testCreateBranch() {
        Franchise franchise = Franchise.builder()
            .id("1")
            .name("Test Franchise")
            .branchIds(new ArrayList<>())
            .build();

        Branch branch = Branch.builder()
            .id("branch1")
            .name("Test Branch")
            .franchiseId("1")
            .productIds(new ArrayList<>())
            .build();

        when(franchiseRepository.findById("1"))
            .thenReturn(Mono.just(franchise));
        when(branchRepository.save(any(Branch.class)))
            .thenReturn(Mono.just(branch));
        when(franchiseRepository.save(any(Franchise.class)))
            .thenReturn(Mono.just(franchise));

        StepVerifier.create(branchService.createBranch("1", "Test Branch"))
            .expectNext(branch)
            .verifyComplete();
    }

    @Test
    void testGetBranchById() {
        Branch branch = Branch.builder()
            .id("branch1")
            .name("Test Branch")
            .franchiseId("1")
            .productIds(new ArrayList<>())
            .build();

        when(branchRepository.findById("branch1"))
            .thenReturn(Mono.just(branch));

        StepVerifier.create(branchService.getBranchById("branch1"))
            .expectNext(branch)
            .verifyComplete();
    }

    @Test
    void testGetBranchesByFranchiseId() {
        Branch branch1 = Branch.builder()
            .id("branch1")
            .name("Branch 1")
            .franchiseId("1")
            .productIds(new ArrayList<>())
            .build();
        
        Branch branch2 = Branch.builder()
            .id("branch2")
            .name("Branch 2")
            .franchiseId("1")
            .productIds(new ArrayList<>())
            .build();

        when(branchRepository.findByFranchiseId("1"))
            .thenReturn(Flux.just(branch1, branch2));

        StepVerifier.create(branchService.getBranchesByFranchiseId("1"))
            .expectNext(branch1)
            .expectNext(branch2)
            .verifyComplete();
    }

    @Test
    void testUpdateBranchName() {
        Branch branch = Branch.builder()
            .id("branch1")
            .name("Old Name")
            .franchiseId("1")
            .productIds(new ArrayList<>())
            .build();

        Branch updatedBranch = Branch.builder()
            .id("branch1")
            .name("New Name")
            .franchiseId("1")
            .productIds(new ArrayList<>())
            .build();

        when(branchRepository.findById("branch1"))
            .thenReturn(Mono.just(branch));
        when(branchRepository.save(any(Branch.class)))
            .thenReturn(Mono.just(updatedBranch));

        StepVerifier.create(branchService.updateBranchName("branch1", "New Name"))
            .expectNext(updatedBranch)
            .verifyComplete();
    }
}
