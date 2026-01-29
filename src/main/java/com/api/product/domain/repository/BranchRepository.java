package com.api.product.domain.repository;

import com.api.product.domain.model.Branch;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface BranchRepository extends ReactiveMongoRepository<Branch, String> {
    Flux<Branch> findByFranchiseId(String franchiseId);
    Mono<Void> deleteByFranchiseId(String franchiseId);
}
