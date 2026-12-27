package com.nordhamn.data.creditcheck;

import java.util.Optional;
import java.util.UUID;

import com.nordhamn.data.bureau.BureauClient;
import com.nordhamn.data.bureau.BureauClient.BureauReport;
import com.nordhamn.data.creditcheck.CreditCheckController.CreditCheckResponse;
import com.nordhamn.data.customer.Customer;
import com.nordhamn.data.customer.CustomerNotFoundException;
import com.nordhamn.data.customer.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CreditCheckService {

    private static final Logger log = LoggerFactory.getLogger(CreditCheckService.class);

    private final CustomerRepository customers;
    private final BureauClient bureauClient;
    private final CreditCheckStore store;

    public CreditCheckService(CustomerRepository customers, BureauClient bureauClient, CreditCheckStore store) {
        this.customers = customers;
        this.bureauClient = bureauClient;
        this.store = store;
    }

    /**
     * This method has no @Transactional on purpose. The bureau call can take 2 seconds,
     * and a database connection must not wait for it. The transaction starts later, inside the store.
     */
    public CreditCheckResponse start(Long customerId, String officerEmail) {
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        UUID requestId = UUID.randomUUID();
        log.info("requestId={} credit check started, customer {}", requestId, customerId);

        Optional<BureauReport> report = bureauClient.fetch(customer.getPersonalNumber());
        store.save(requestId, customerId, officerEmail, report);

        return new CreditCheckResponse(requestId, report.isPresent());
    }
}
