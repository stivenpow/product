package com.api.product.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductWithBranchResponse {
    private String productId;
    private String productName;
    private Integer stock;
    private String branchId;
    private String branchName;
}
