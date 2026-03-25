package com.accenture.franchise.application.dto;

public record TopStockProductByBranchResponse(
        String branchId,
        String branchName,
        String productId,
        String productName,
        Integer stock
) {
}
