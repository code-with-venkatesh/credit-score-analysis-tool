package com.nordhamn.data.creditcheck;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CreditCheckController {

    public record CreditCheckResponse(UUID requestId, boolean bureauDataAvailable) { }

    private final CreditCheckService creditCheckService;

    public CreditCheckController(CreditCheckService creditCheckService) {
        this.creditCheckService = creditCheckService;
    }

    /** 202 means: we accepted the work, the score comes a little later. */
    @PostMapping("/api/customers/{customerId}/credit-check")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CreditCheckResponse start(@PathVariable Long customerId, @AuthenticationPrincipal Jwt officer) {
        return creditCheckService.start(customerId, officer.getSubject());
    }
}
