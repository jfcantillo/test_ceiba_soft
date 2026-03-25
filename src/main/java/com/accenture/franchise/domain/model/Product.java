package com.accenture.franchise.domain.model;

public record Product(
        String id,
        String name,
        Integer stock
) {
    public Product {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("Product stock cannot be negative");
        }
    }

    public Product withName(String newName) {
        return new Product(this.id, newName, this.stock);
    }

    public Product withStock(Integer newStock) {
        return new Product(this.id, this.name, newStock);
    }
}
