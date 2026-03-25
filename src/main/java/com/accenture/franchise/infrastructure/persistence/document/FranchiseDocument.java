package com.accenture.franchise.infrastructure.persistence.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "franchises")
public record FranchiseDocument(
        @Id
        String id,
        String name,
        List<BranchDocument> branches
) {
}
