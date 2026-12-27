package com.nordhamn.scoring.score;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditScoreRepository extends JpaRepository<CreditScore, Long> {

    Optional<CreditScore> findByRequestId(UUID requestId);

    Optional<CreditScore> findFirstByCustomerIdOrderByIdDesc(Long customerId);

    List<CreditScore> findTop20ByCustomerIdOrderByIdDesc(Long customerId);
}
