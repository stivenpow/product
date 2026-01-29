package com.api.product.application.service;

import com.api.product.domain.model.Franchise;
import com.api.product.domain.model.Branch;
import com.api.product.domain.repository.FranchiseRepository;
import com.api.product.domain.repository.BranchRepository;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseServiceTest {
    
    @Mock
    private FranchiseRepository franchiseRepository;
    
    @Mock
    private BranchRepository branchRepository;
    
    @Mock
    private ProductRepository productRepository;
    
    private FranchiseService franchiseService;

    @BeforeEach
    void setUp() {
        franchiseService = new FranchiseService(franchiseRepository, branchRepository, productRepository);
    }

    @Test
    void testCreateFranchise() {
        Franchise franchise = Franchise.builder()
            .id("1")
            .name("Test Franchise")
            .branchIds(new ArrayList<>())
            .build();

        when(franchiseRepository.save(any(Franchise.class)))
            .thenReturn(Mono.just(franchise));

        StepVerifier.create(franchiseService.createFranchise("Test Franchise"))
            .expectNext(franchise)
            .verifyComplete();
    }

    @Test
    void testGetFranchiseById() {
        Franchise franchise = Franchise.builder()
            .id("1")
            .name("Test Franchise")
            .branchIds(new ArrayList<>())
            .build();

        when(franchiseRepository.findById("1"))
            .thenReturn(Mono.just(franchise));

        StepVerifier.create(franchiseService.getFranchiseById("1"))
            .expectNext(franchise)
            .verifyComplete();
    }

    @Test
    void testGetAllFranchises() {
        Franchise franchise1 = Franchise.builder()
            .id("1")
            .name("Franchise 1")
            .branchIds(new ArrayList<>())
            .build();
        
        Franchise franchise2 = Franchise.builder()
            .id("2")
            .name("Franchise 2")
            .branchIds(new ArrayList<>())
            .build();

        when(franchiseRepository.findAll())
            .thenReturn(Flux.just(franchise1, franchise2));

        StepVerifier.create(franchiseService.getAllFranchises())
            .expectNext(franchise1)
            .expectNext(franchise2)
            .verifyComplete();
    }

    @Test
    void testUpdateFranchiseName() {
        Franchise franchise = Franchise.builder()
            .id("1")
            .name("Old Name")
            .branchIds(new ArrayList<>())
            .build();

        Franchise updatedFranchise = Franchise.builder()
            .id("1")
            .name("New Name")
            .branchIds(new ArrayList<>())
            .build();

        when(franchiseRepository.findById("1"))
            .thenReturn(Mono.just(franchise));
        when(franchiseRepository.save(any(Franchise.class)))
            .thenReturn(Mono.just(updatedFranchise));

        StepVerifier.create(franchiseService.updateFranchiseName("1", "New Name"))
            .expectNext(updatedFranchise)
            .verifyComplete();
    }

    @Test
    void testDeleteFranchise() {
        when(franchiseRepository.findById("1"))
            .thenReturn(Mono.empty());
        when(branchRepository.findByFranchiseId("1"))
            .thenReturn(Flux.empty());
        when(branchRepository.deleteByFranchiseId("1"))
            .thenReturn(Mono.empty());
        when(franchiseRepository.deleteById("1"))
            .thenReturn(Mono.empty());

        StepVerifier.create(franchiseService.deleteFranchise("1"))
            .verifyComplete();
    }
}
