package com.accenture.franchise.domain.model;

import java.util.List;

public record Franchise(
        String id,
        String name,
        List<Branch> branches
) {
    public Franchise {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Franchise name cannot be empty");
        }
        branches = branches == null ? List.of() : List.copyOf(branches);
    }

    public Franchise withName(String newName) {
        return new Franchise(this.id, newName, this.branches);
    }

    public Franchise withBranches(List<Branch> newBranches) {
        return new Franchise(this.id, this.name, newBranches);
    }
}
