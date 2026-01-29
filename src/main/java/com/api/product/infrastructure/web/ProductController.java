package com.api.product.infrastructure.web;

import com.api.product.domain.model.Product;
import com.api.product.application.service.ProductService;
import com.api.product.application.dto.CreateProductRequest;
import com.api.product.application.dto.UpdateProductStockRequest;
import com.api.product.application.dto.UpdateProductRequest;
import com.api.product.application.dto.ProductWithBranchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises/{franchiseId}/branches/{branchId}/products")
@RequiredArgsConstructor
public class ProductController {
    
    private final ProductService productService;

    @PostMapping
    public Mono<ResponseEntity<Product>> createProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody CreateProductRequest request) {
        return productService.createProduct(branchId, request.getName(), request.getStock())
            .map(product -> ResponseEntity.status(HttpStatus.CREATED).body(product))
            .onErrorReturn(ResponseEntity.badRequest().build());
    }

    @GetMapping("/{productId}")
    public Mono<ResponseEntity<Product>> getProductById(@PathVariable String productId) {
        return productService.getProductById(productId)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Flux<Product> getProductsByBranchId(@PathVariable String branchId) {
        return productService.getProductsByBranchId(branchId);
    }

    @PatchMapping("/{productId}/stock")
    public Mono<ResponseEntity<Product>> updateProductStock(
            @PathVariable String productId,
            @Valid @RequestBody UpdateProductStockRequest request) {
        return productService.updateProductStock(productId, request.getStock())
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PutMapping("/{productId}")
    public Mono<ResponseEntity<Product>> updateProductName(
            @PathVariable String productId,
            @Valid @RequestBody UpdateProductRequest request) {
        return productService.updateProductName(productId, request.getName())
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{productId}")
    public Mono<ResponseEntity<Void>> deleteProduct(
            @PathVariable String branchId,
            @PathVariable String productId) {
        return productService.deleteProduct(branchId, productId)
            .then(Mono.just(ResponseEntity.noContent().<Void>build()))
            .onErrorReturn(ResponseEntity.notFound().build());
    }
}
