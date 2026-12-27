package com.nordhamn.data.customer;

import java.util.List;

import com.nordhamn.data.customer.FinancialRecord.Source;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    List<FinancialRecord> findByCustomerId(Long customerId);

    // one delete query, instead of loading each row and deleting it
    @Modifying
    @Query("delete from FinancialRecord r where r.customerId = :customerId and r.source = :source")
    void deleteByCustomerAndSource(Long customerId, Source source);
}
