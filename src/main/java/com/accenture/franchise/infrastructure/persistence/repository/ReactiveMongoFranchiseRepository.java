package com.accenture.franchise.infrastructure.persistence.repository;

import com.accenture.franchise.infrastructure.persistence.document.FranchiseDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ReactiveMongoFranchiseRepository extends ReactiveMongoRepository<FranchiseDocument, String> {
}
