package com.api.product.application.service;

import com.api.product.domain.model.Product;
import com.api.product.domain.model.Branch;
import com.api.product.domain.repository.ProductRepository;
import com.api.product.domain.repository.BranchRepository;
import com.api.product.application.dto.ProductWithBranchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public Mono<Product> createProduct(String branchId, String name, Integer stock) {
        return branchRepository.findById(branchId)
            .flatMap(branch -> {
                Product product = Product.builder()
                    .name(name)
                    .stock(stock)
                    .branchId(branchId)
                    .build();
                return productRepository.save(product)
                    .flatMap(savedProduct -> {
                        branch.getProductIds().add(savedProduct.getId());
                        return branchRepository.save(branch)
                            .thenReturn(savedProduct);
                    });
            });
    }

    public Mono<Product> getProductById(String id) {
        return productRepository.findById(id);
    }

    public Flux<Product> getProductsByBranchId(String branchId) {
        return productRepository.findByBranchId(branchId);
    }

    public Mono<Product> updateProductStock(String productId, Integer newStock) {
        return productRepository.findById(productId)
            .flatMap(product -> {
                product.setStock(newStock);
                return productRepository.save(product);
            });
    }

    public Mono<Product> updateProductName(String productId, String newName) {
        return productRepository.findById(productId)
            .flatMap(product -> {
                product.setName(newName);
                return productRepository.save(product);
            });
    }

    public Mono<Void> deleteProduct(String branchId, String productId) {
        return branchRepository.findById(branchId)
            .flatMap(branch -> {
                branch.getProductIds().remove(productId);
                return branchRepository.save(branch)
                    .then(productRepository.deleteById(productId));
            });
    }

    public Flux<ProductWithBranchResponse> getProductsWithHighestStockByFranchise(String franchiseId) {
        return branchRepository.findByFranchiseId(franchiseId)
            .flatMap(branch -> 
                productRepository.findByBranchId(branch.getId())
                    .collectList()
                    .flatMapIterable(products -> products)
                    .map(product -> ProductWithBranchResponse.builder()
                        .productId(product.getId())
                        .productName(product.getName())
                        .stock(product.getStock())
                        .branchId(branch.getId())
                        .branchName(branch.getName())
                        .build())
            )
            .collectList()
            .flatMapIterable(products -> {
                if (products.isEmpty()) {
                    return products;
                }
                
                return products.stream()
                    .sorted((p1, p2) -> p2.getStock().compareTo(p1.getStock()))
                    .limit(1)
                    .toList();
            })
            .mergeWith(
                branchRepository.findByFranchiseId(franchiseId)
                    .flatMap(branch -> 
                        productRepository.findByBranchId(branch.getId())
                            .collectList()
                            .flatMapIterable(products -> products)
                            .map(product -> ProductWithBranchResponse.builder()
                                .productId(product.getId())
                                .productName(product.getName())
                                .stock(product.getStock())
                                .branchId(branch.getId())
                                .branchName(branch.getName())
                                .build())
                    )
                    .collectList()
                    .flatMapIterable(products -> {
                        if (products.isEmpty()) {
                            return products;
                        }
                        
                        int maxStock = products.stream()
                            .mapToInt(ProductWithBranchResponse::getStock)
                            .max()
                            .orElse(0);
                        
                        return products.stream()
                            .filter(p -> p.getStock() == maxStock)
                            .toList();
                    })
            )
            .distinct();
    }

    public Flux<ProductWithBranchResponse> getTopProductsByStockInFranchise(String franchiseId) {
        return branchRepository.findByFranchiseId(franchiseId)
            .flatMap(branch -> 
                productRepository.findByBranchId(branch.getId())
                    .map(product -> ProductWithBranchResponse.builder()
                        .productId(product.getId())
                        .productName(product.getName())
                        .stock(product.getStock())
                        .branchId(branch.getId())
                        .branchName(branch.getName())
                        .build())
            )
            .collectList()
            .flatMapIterable(products -> {
                if (products.isEmpty()) {
                    return products;
                }
                
                int maxStock = products.stream()
                    .mapToInt(ProductWithBranchResponse::getStock)
                    .max()
                    .orElse(0);
                
                return products.stream()
                    .filter(p -> p.getStock() == maxStock)
                    .toList();
            });
    }
}
