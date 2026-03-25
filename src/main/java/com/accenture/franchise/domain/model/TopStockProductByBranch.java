package com.accenture.franchise.domain.model;

public record TopStockProductByBranch(
        String branchId,
        String branchName,
        String productId,
        String productName,
        Integer stock
) {
}
