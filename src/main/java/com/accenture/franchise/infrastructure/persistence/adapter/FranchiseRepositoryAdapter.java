package com.accenture.franchise.infrastructure.persistence.adapter;

import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.repository.FranchiseRepository;
import com.accenture.franchise.infrastructure.persistence.document.BranchDocument;
import com.accenture.franchise.infrastructure.persistence.document.FranchiseDocument;
import com.accenture.franchise.infrastructure.persistence.document.ProductDocument;
import com.accenture.franchise.infrastructure.persistence.repository.ReactiveMongoFranchiseRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class FranchiseRepositoryAdapter implements FranchiseRepository {

    private final ReactiveMongoFranchiseRepository repository;

    public FranchiseRepositoryAdapter(ReactiveMongoFranchiseRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        return repository.save(toDocument(franchise)).map(this::toDomain);
    }

    @Override
    public Mono<Franchise> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Flux<Franchise> findAll() {
        return repository.findAll().map(this::toDomain);
    }

    private FranchiseDocument toDocument(Franchise franchise) {
        return new FranchiseDocument(
                franchise.id(),
                franchise.name(),
                franchise.branches().stream().map(this::toDocument).toList()
        );
    }

    private BranchDocument toDocument(Branch branch) {
        return new BranchDocument(
                branch.id(),
                branch.name(),
                branch.products().stream().map(this::toDocument).toList()
        );
    }

    private ProductDocument toDocument(Product product) {
        return new ProductDocument(product.id(), product.name(), product.stock());
    }

    private Franchise toDomain(FranchiseDocument franchiseDocument) {
        return new Franchise(
                franchiseDocument.id(),
                franchiseDocument.name(),
                safeBranches(franchiseDocument.branches()).stream().map(this::toDomain).toList()
        );
    }

    private Branch toDomain(BranchDocument branchDocument) {
        return new Branch(
                branchDocument.id(),
                branchDocument.name(),
                safeProducts(branchDocument.products()).stream().map(this::toDomain).toList()
        );
    }

    private Product toDomain(ProductDocument productDocument) {
        return new Product(productDocument.id(), productDocument.name(), productDocument.stock());
    }

    private List<BranchDocument> safeBranches(List<BranchDocument> branches) {
        return branches == null ? List.of() : branches;
    }

    private List<ProductDocument> safeProducts(List<ProductDocument> products) {
        return products == null ? List.of() : products;
    }
}
