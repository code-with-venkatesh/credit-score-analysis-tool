package com.nordhamn.report;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.nordhamn.report.event.CreditScoreUpdated.Band;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditReportRepository extends JpaRepository<CreditReport, Long> {

    Optional<CreditReport> findByRequestId(UUID requestId);

    Optional<CreditReport> findFirstByCustomerIdOrderByIdDesc(Long customerId);

    List<CreditReport> findTop50ByBandOrderByIdDesc(Band band);
}
