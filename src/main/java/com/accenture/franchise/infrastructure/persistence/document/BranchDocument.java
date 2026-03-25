package com.accenture.franchise.infrastructure.persistence.document;

import java.util.List;

public record BranchDocument(
        String id,
        String name,
        List<ProductDocument> products
) {
}
