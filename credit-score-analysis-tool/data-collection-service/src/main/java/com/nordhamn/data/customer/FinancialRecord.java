package com.nordhamn.data.customer;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "financial_records")
public class FinancialRecord {

    public enum Type { SALARY, LOAN_EMI, MISSED_PAYMENT }

    public enum Source { BANK, BUREAU }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;

    @Enumerated(EnumType.STRING)
    private Type type;

    @Enumerated(EnumType.STRING)
    private Source source;

    private BigDecimal amount;      // money is never a double
    private LocalDate recordDate;

    protected FinancialRecord() {
    }

    public FinancialRecord(Long customerId, Type type, Source source, BigDecimal amount, LocalDate recordDate) {
        this.customerId = customerId;
        this.type = type;
        this.source = source;
        this.amount = amount;
        this.recordDate = recordDate;
    }

    public Type getType() { return type; }
    public Source getSource() { return source; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getRecordDate() { return recordDate; }
}
