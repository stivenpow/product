package com.api.product.infrastructure.web;

import com.api.product.application.service.ProductService;
import com.api.product.application.dto.ProductWithBranchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises/{franchiseId}")
@RequiredArgsConstructor
public class FranchiseProductController {
    
    private final ProductService productService;

    @GetMapping("/top-stock-products")
    public Flux<ProductWithBranchResponse> getTopStockProductsByFranchise(@PathVariable String franchiseId) {
        return productService.getTopProductsByStockInFranchise(franchiseId);
    }
}
