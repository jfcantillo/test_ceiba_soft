package com.accenture.franchise.application.usecase;

import com.accenture.franchise.domain.exception.NotFoundException;
import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.model.TopStockProductByBranch;
import com.accenture.franchise.domain.repository.FranchiseRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Service
public class FranchiseUseCase {

    private final FranchiseRepository franchiseRepository;

    public FranchiseUseCase(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<Franchise> createFranchise(String name) {
        Franchise franchise = new Franchise(UUID.randomUUID().toString(), name, List.of());
        return franchiseRepository.save(franchise);
    }

    public Mono<Franchise> addBranch(String franchiseId, String branchName) {
        return loadFranchise(franchiseId)
                .flatMap(franchise -> {
                    List<Branch> branches = new ArrayList<>(franchise.branches());
                    branches.add(new Branch(UUID.randomUUID().toString(), branchName, List.of()));
                    return franchiseRepository.save(franchise.withBranches(branches));
                });
    }

    public Mono<Franchise> addProduct(String franchiseId, String branchId, String productName, Integer stock) {
        return loadFranchise(franchiseId)
                .flatMap(franchise -> {
                    ensureBranchExists(franchise, branchId);
                    Franchise updated = franchise.withBranches(
                            franchise.branches().stream()
                                    .map(branch -> {
                                        if (!branch.id().equals(branchId)) {
                                            return branch;
                                        }
                                        List<Product> products = new ArrayList<>(branch.products());
                                        products.add(new Product(UUID.randomUUID().toString(), productName, stock));
                                        return branch.withProducts(products);
                                    })
                                    .toList()
                    );
                    return franchiseRepository.save(updated);
                });
    }

    public Mono<Franchise> deleteProduct(String franchiseId, String branchId, String productId) {
        return loadFranchise(franchiseId)
                .flatMap(franchise -> {
                    Branch branch = getBranchOrThrow(franchise, branchId);
                    ensureProductExists(branch, productId);
                    Franchise updated = franchise.withBranches(
                            franchise.branches().stream()
                                    .map(currentBranch -> {
                                        if (!currentBranch.id().equals(branchId)) {
                                            return currentBranch;
                                        }
                                        List<Product> updatedProducts = currentBranch.products().stream()
                                                .filter(product -> !product.id().equals(productId))
                                                .toList();
                                        return currentBranch.withProducts(updatedProducts);
                                    })
                                    .toList()
                    );
                    return franchiseRepository.save(updated);
                });
    }

    public Mono<Franchise> updateProductStock(String franchiseId, String branchId, String productId, Integer stock) {
        return loadFranchise(franchiseId)
                .flatMap(franchise -> {
                    Branch branch = getBranchOrThrow(franchise, branchId);
                    ensureProductExists(branch, productId);
                    Franchise updated = franchise.withBranches(
                            franchise.branches().stream()
                                    .map(currentBranch -> updateProductInsideBranch(currentBranch, branchId, productId,
                                            product -> product.withStock(stock)))
                                    .toList()
                    );
                    return franchiseRepository.save(updated);
                });
    }

    public Mono<Franchise> updateFranchiseName(String franchiseId, String name) {
        return loadFranchise(franchiseId)
                .map(franchise -> franchise.withName(name))
                .flatMap(franchiseRepository::save);
    }

    public Mono<Franchise> updateBranchName(String franchiseId, String branchId, String name) {
        return loadFranchise(franchiseId)
                .flatMap(franchise -> {
                    ensureBranchExists(franchise, branchId);
                    Franchise updated = franchise.withBranches(
                            franchise.branches().stream()
                                    .map(branch -> branch.id().equals(branchId) ? branch.withName(name) : branch)
                                    .toList()
                    );
                    return franchiseRepository.save(updated);
                });
    }

    public Mono<Franchise> updateProductName(String franchiseId, String branchId, String productId, String name) {
        return loadFranchise(franchiseId)
                .flatMap(franchise -> {
                    Branch branch = getBranchOrThrow(franchise, branchId);
                    ensureProductExists(branch, productId);
                    Franchise updated = franchise.withBranches(
                            franchise.branches().stream()
                                    .map(currentBranch -> updateProductInsideBranch(currentBranch, branchId, productId,
                                            product -> product.withName(name)))
                                    .toList()
                    );
                    return franchiseRepository.save(updated);
                });
    }

    public Flux<TopStockProductByBranch> getTopStockProductsByBranch(String franchiseId) {
        return loadFranchise(franchiseId)
                .flatMapMany(franchise -> Flux.fromIterable(franchise.branches())
                        .filter(branch -> !branch.products().isEmpty())
                        .map(branch -> branch.products().stream()
                                .max(Comparator.comparing(Product::stock))
                                .map(product -> new TopStockProductByBranch(
                                        branch.id(),
                                        branch.name(),
                                        product.id(),
                                        product.name(),
                                        product.stock()
                                ))
                                .orElseThrow())
                );
    }

    private Mono<Franchise> loadFranchise(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new NotFoundException("Franchise not found: " + franchiseId)));
    }

    private void ensureBranchExists(Franchise franchise, String branchId) {
        getBranchOrThrow(franchise, branchId);
    }

    private Branch getBranchOrThrow(Franchise franchise, String branchId) {
        return franchise.branches().stream()
                .filter(branch -> branch.id().equals(branchId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Branch not found: " + branchId));
    }

    private void ensureProductExists(Branch branch, String productId) {
        branch.products().stream()
                .filter(product -> product.id().equals(productId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
    }

    private Branch updateProductInsideBranch(Branch branch,
                                             String branchId,
                                             String productId,
                                             Function<Product, Product> updater) {
        if (!branch.id().equals(branchId)) {
            return branch;
        }

        List<Product> updatedProducts = branch.products().stream()
                .map(product -> product.id().equals(productId) ? updater.apply(product) : product)
                .toList();
        return branch.withProducts(updatedProducts);
    }
}
