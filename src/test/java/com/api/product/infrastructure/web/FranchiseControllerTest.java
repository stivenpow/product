package com.api.product.infrastructure.web;

import com.api.product.domain.model.Franchise;
import com.api.product.application.service.FranchiseService;
import com.api.product.application.dto.CreateFranchiseRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseControllerTest {
    
    @Mock
    private FranchiseService franchiseService;
    
    private FranchiseController franchiseController;
    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        franchiseController = new FranchiseController(franchiseService);
        webTestClient = WebTestClient.bindToController(franchiseController).build();
    }

    @Test
    void testCreateFranchise() {
        Franchise franchise = Franchise.builder()
            .id("1")
            .name("Test Franchise")
            .branchIds(new ArrayList<>())
            .build();

        when(franchiseService.createFranchise("Test Franchise"))
            .thenReturn(Mono.just(franchise));

        webTestClient.post()
            .uri("/api/franchises")
            .bodyValue(new CreateFranchiseRequest("Test Franchise"))
            .exchange()
            .expectStatus().isCreated()
            .expectBody(Franchise.class)
            .isEqualTo(franchise);
    }

    @Test
    void testGetFranchiseById() {
        Franchise franchise = Franchise.builder()
            .id("1")
            .name("Test Franchise")
            .branchIds(new ArrayList<>())
            .build();

        when(franchiseService.getFranchiseById("1"))
            .thenReturn(Mono.just(franchise));

        webTestClient.get()
            .uri("/api/franchises/1")
            .exchange()
            .expectStatus().isOk()
            .expectBody(Franchise.class)
            .isEqualTo(franchise);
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

        when(franchiseService.getAllFranchises())
            .thenReturn(Flux.just(franchise1, franchise2));

        webTestClient.get()
            .uri("/api/franchises")
            .exchange()
            .expectStatus().isOk()
            .expectBodyList(Franchise.class)
            .hasSize(2);
    }

    @Test
    void testDeleteFranchise() {
        when(franchiseService.deleteFranchise("1"))
            .thenReturn(Mono.empty());

        webTestClient.delete()
            .uri("/api/franchises/1")
            .exchange()
            .expectStatus().isNoContent();
    }
}
