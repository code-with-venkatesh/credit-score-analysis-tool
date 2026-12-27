package com.nordhamn.report;

import java.time.Instant;
import java.util.List;

import com.nordhamn.report.event.CreditScoreUpdated.Band;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    public record ReportResponse(Long id, Long customerId, int score, Band band, String suggestion,
                                 List<String> reasons, Instant createdAt) {
        static ReportResponse from(CreditReport r) {
            return new ReportResponse(r.getId(), r.getCustomerId(), r.getScore(), r.getBand(), r.getSuggestion(),
                    r.getReasons(), r.getCreatedAt());
        }
    }

    private final CreditReportRepository reports;

    public ReportController(CreditReportRepository reports) {
        this.reports = reports;
    }

    @GetMapping("/{customerId}/latest")
    public ResponseEntity<ReportResponse> latest(@PathVariable Long customerId) {
        return ResponseEntity.of(reports.findFirstByCustomerIdOrderByIdDesc(customerId).map(ReportResponse::from));
    }

    /** Only a manager can see the list of risky customers. */
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public List<ReportResponse> byBand(@RequestParam Band band) {
        return reports.findTop50ByBandOrderByIdDesc(band).stream().map(ReportResponse::from).toList();
    }
}
