package com.accenture.franchise.infrastructure.controller;

import com.accenture.franchise.application.dto.CreateBranchRequest;
import com.accenture.franchise.application.dto.CreateFranchiseRequest;
import com.accenture.franchise.application.dto.CreateProductRequest;
import com.accenture.franchise.application.dto.FranchiseResponse;
import com.accenture.franchise.application.dto.TopStockProductByBranchResponse;
import com.accenture.franchise.application.dto.UpdateNameRequest;
import com.accenture.franchise.application.dto.UpdateStockRequest;
import com.accenture.franchise.application.mapper.FranchiseMapper;
import com.accenture.franchise.application.usecase.FranchiseUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises")
public class FranchiseController {

    private final FranchiseUseCase franchiseUseCase;
    private final FranchiseMapper franchiseMapper;

    public FranchiseController(FranchiseUseCase franchiseUseCase, FranchiseMapper franchiseMapper) {
        this.franchiseUseCase = franchiseUseCase;
        this.franchiseMapper = franchiseMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> createFranchise(@Valid @RequestBody CreateFranchiseRequest request) {
        return franchiseUseCase.createFranchise(request.name())
                .map(franchiseMapper::toResponse);
    }

    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> addBranch(@PathVariable String franchiseId,
                                             @Valid @RequestBody CreateBranchRequest request) {
        return franchiseUseCase.addBranch(franchiseId, request.name())
                .map(franchiseMapper::toResponse);
    }

    @PostMapping("/{franchiseId}/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FranchiseResponse> addProduct(@PathVariable String franchiseId,
                                              @PathVariable String branchId,
                                              @Valid @RequestBody CreateProductRequest request) {
        return franchiseUseCase.addProduct(franchiseId, branchId, request.name(), request.stock())
                .map(franchiseMapper::toResponse);
    }

    @DeleteMapping("/{franchiseId}/branches/{branchId}/products/{productId}")
    public Mono<FranchiseResponse> deleteProduct(@PathVariable String franchiseId,
                                                 @PathVariable String branchId,
                                                 @PathVariable String productId) {
        return franchiseUseCase.deleteProduct(franchiseId, branchId, productId)
                .map(franchiseMapper::toResponse);
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/stock")
    public Mono<FranchiseResponse> updateProductStock(@PathVariable String franchiseId,
                                                      @PathVariable String branchId,
                                                      @PathVariable String productId,
                                                      @Valid @RequestBody UpdateStockRequest request) {
        return franchiseUseCase.updateProductStock(franchiseId, branchId, productId, request.stock())
                .map(franchiseMapper::toResponse);
    }

    @PatchMapping("/{franchiseId}/name")
    public Mono<FranchiseResponse> updateFranchiseName(@PathVariable String franchiseId,
                                                       @Valid @RequestBody UpdateNameRequest request) {
        return franchiseUseCase.updateFranchiseName(franchiseId, request.name())
                .map(franchiseMapper::toResponse);
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/name")
    public Mono<FranchiseResponse> updateBranchName(@PathVariable String franchiseId,
                                                    @PathVariable String branchId,
                                                    @Valid @RequestBody UpdateNameRequest request) {
        return franchiseUseCase.updateBranchName(franchiseId, branchId, request.name())
                .map(franchiseMapper::toResponse);
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/name")
    public Mono<FranchiseResponse> updateProductName(@PathVariable String franchiseId,
                                                     @PathVariable String branchId,
                                                     @PathVariable String productId,
                                                     @Valid @RequestBody UpdateNameRequest request) {
        return franchiseUseCase.updateProductName(franchiseId, branchId, productId, request.name())
                .map(franchiseMapper::toResponse);
    }

    @GetMapping("/{franchiseId}/top-stock-products-by-branch")
    public Flux<TopStockProductByBranchResponse> getTopStockProductsByBranch(@PathVariable String franchiseId) {
        return franchiseUseCase.getTopStockProductsByBranch(franchiseId)
                .map(franchiseMapper::toTopStockResponse);
    }
}
