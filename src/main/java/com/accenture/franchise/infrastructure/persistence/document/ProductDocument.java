package com.accenture.franchise.infrastructure.persistence.document;

public record ProductDocument(
        String id,
        String name,
        Integer stock
) {
}
