package com.accenture.franchise.domain.model;

import java.util.List;

public record Branch(
        String id,
        String name,
        List<Product> products
) {
    public Branch {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Branch name cannot be empty");
        }
        products = products == null ? List.of() : List.copyOf(products);
    }

    public Branch withName(String newName) {
        return new Branch(this.id, newName, this.products);
    }

    public Branch withProducts(List<Product> newProducts) {
        return new Branch(this.id, this.name, newProducts);
    }
}
