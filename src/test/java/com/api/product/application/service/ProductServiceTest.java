package com.api.product.application.service;

import com.api.product.domain.model.Product;
import com.api.product.domain.model.Branch;
import com.api.product.domain.repository.ProductRepository;
import com.api.product.domain.repository.BranchRepository;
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
class ProductServiceTest {
    
    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private BranchRepository branchRepository;
    
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, branchRepository);
    }

    @Test
    void testCreateProduct() {
        Branch branch = Branch.builder()
            .id("branch1")
            .name("Test Branch")
            .franchiseId("1")
            .productIds(new ArrayList<>())
            .build();

        Product product = Product.builder()
            .id("product1")
            .name("Test Product")
            .stock(10)
            .branchId("branch1")
            .build();

        when(branchRepository.findById("branch1"))
            .thenReturn(Mono.just(branch));
        when(productRepository.save(any(Product.class)))
            .thenReturn(Mono.just(product));
        when(branchRepository.save(any(Branch.class)))
            .thenReturn(Mono.just(branch));

        StepVerifier.create(productService.createProduct("branch1", "Test Product", 10))
            .expectNext(product)
            .verifyComplete();
    }

    @Test
    void testGetProductById() {
        Product product = Product.builder()
            .id("product1")
            .name("Test Product")
            .stock(10)
            .branchId("branch1")
            .build();

        when(productRepository.findById("product1"))
            .thenReturn(Mono.just(product));

        StepVerifier.create(productService.getProductById("product1"))
            .expectNext(product)
            .verifyComplete();
    }

    @Test
    void testGetProductsByBranchId() {
        Product product1 = Product.builder()
            .id("product1")
            .name("Product 1")
            .stock(10)
            .branchId("branch1")
            .build();
        
        Product product2 = Product.builder()
            .id("product2")
            .name("Product 2")
            .stock(20)
            .branchId("branch1")
            .build();

        when(productRepository.findByBranchId("branch1"))
            .thenReturn(Flux.just(product1, product2));

        StepVerifier.create(productService.getProductsByBranchId("branch1"))
            .expectNext(product1)
            .expectNext(product2)
            .verifyComplete();
    }

    @Test
    void testUpdateProductStock() {
        Product product = Product.builder()
            .id("product1")
            .name("Test Product")
            .stock(10)
            .branchId("branch1")
            .build();

        Product updatedProduct = Product.builder()
            .id("product1")
            .name("Test Product")
            .stock(20)
            .branchId("branch1")
            .build();

        when(productRepository.findById("product1"))
            .thenReturn(Mono.just(product));
        when(productRepository.save(any(Product.class)))
            .thenReturn(Mono.just(updatedProduct));

        StepVerifier.create(productService.updateProductStock("product1", 20))
            .expectNext(updatedProduct)
            .verifyComplete();
    }

    @Test
    void testUpdateProductName() {
        Product product = Product.builder()
            .id("product1")
            .name("Old Name")
            .stock(10)
            .branchId("branch1")
            .build();

        Product updatedProduct = Product.builder()
            .id("product1")
            .name("New Name")
            .stock(10)
            .branchId("branch1")
            .build();

        when(productRepository.findById("product1"))
            .thenReturn(Mono.just(product));
        when(productRepository.save(any(Product.class)))
            .thenReturn(Mono.just(updatedProduct));

        StepVerifier.create(productService.updateProductName("product1", "New Name"))
            .expectNext(updatedProduct)
            .verifyComplete();
    }

    @Test
    void testDeleteProduct() {
        Branch branch = Branch.builder()
            .id("branch1")
            .name("Test Branch")
            .franchiseId("1")
            .productIds(new ArrayList<>())
            .build();

        when(branchRepository.findById("branch1"))
            .thenReturn(Mono.just(branch));
        when(branchRepository.save(any(Branch.class)))
            .thenReturn(Mono.just(branch));
        when(productRepository.deleteById("product1"))
            .thenReturn(Mono.empty());

        StepVerifier.create(productService.deleteProduct("branch1", "product1"))
            .verifyComplete();
    }
}
