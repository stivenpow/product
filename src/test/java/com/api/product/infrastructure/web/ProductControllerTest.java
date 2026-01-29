package com.api.product.infrastructure.web;

import com.api.product.domain.model.Product;
import com.api.product.application.service.ProductService;
import com.api.product.application.dto.CreateProductRequest;
import com.api.product.application.dto.UpdateProductStockRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {
    
    @Mock
    private ProductService productService;
    
    private ProductController productController;
    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        productController = new ProductController(productService);
        webTestClient = WebTestClient.bindToController(productController).build();
    }

    @Test
    void testCreateProduct() {
        Product product = Product.builder()
            .id("product1")
            .name("Test Product")
            .stock(10)
            .branchId("branch1")
            .build();

        when(productService.createProduct(anyString(), anyString(), anyInt()))
            .thenReturn(Mono.just(product));

        webTestClient.post()
            .uri("/api/franchises/1/branches/branch1/products")
            .bodyValue(new CreateProductRequest("Test Product", 10))
            .exchange()
            .expectStatus().isCreated()
            .expectBody(Product.class)
            .isEqualTo(product);
    }

    @Test
    void testGetProductById() {
        Product product = Product.builder()
            .id("product1")
            .name("Test Product")
            .stock(10)
            .branchId("branch1")
            .build();

        when(productService.getProductById("product1"))
            .thenReturn(Mono.just(product));

        webTestClient.get()
            .uri("/api/franchises/1/branches/branch1/products/product1")
            .exchange()
            .expectStatus().isOk()
            .expectBody(Product.class)
            .isEqualTo(product);
    }

    @Test
    void testUpdateProductStock() {
        Product product = Product.builder()
            .id("product1")
            .name("Test Product")
            .stock(20)
            .branchId("branch1")
            .build();

        when(productService.updateProductStock("product1", 20))
            .thenReturn(Mono.just(product));

        webTestClient.patch()
            .uri("/api/franchises/1/branches/branch1/products/product1/stock")
            .bodyValue(new UpdateProductStockRequest(20))
            .exchange()
            .expectStatus().isOk();
    }

    @Test
    void testDeleteProduct() {
        when(productService.deleteProduct(anyString(), anyString()))
            .thenReturn(Mono.empty());

        webTestClient.delete()
            .uri("/api/franchises/1/branches/branch1/products/product1")
            .exchange()
            .expectStatus().isNoContent();
    }
}
