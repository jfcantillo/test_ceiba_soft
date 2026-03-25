package com.accenture.franchise.application.mapper;

import com.accenture.franchise.application.dto.BranchResponse;
import com.accenture.franchise.application.dto.FranchiseResponse;
import com.accenture.franchise.application.dto.ProductResponse;
import com.accenture.franchise.application.dto.TopStockProductByBranchResponse;
import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.model.TopStockProductByBranch;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FranchiseMapper {

    public FranchiseResponse toResponse(Franchise franchise) {
        return new FranchiseResponse(
                franchise.id(),
                franchise.name(),
                franchise.branches().stream().map(this::toResponse).toList()
        );
    }

    public BranchResponse toResponse(Branch branch) {
        return new BranchResponse(
                branch.id(),
                branch.name(),
                branch.products().stream().map(this::toResponse).toList()
        );
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(product.id(), product.name(), product.stock());
    }

    public List<TopStockProductByBranchResponse> toTopStockResponse(List<TopStockProductByBranch> items) {
        return items.stream().map(this::toTopStockResponse).toList();
    }

    public TopStockProductByBranchResponse toTopStockResponse(TopStockProductByBranch item) {
        return new TopStockProductByBranchResponse(
                item.branchId(),
                item.branchName(),
                item.productId(),
                item.productName(),
                item.stock()
        );
    }
}
