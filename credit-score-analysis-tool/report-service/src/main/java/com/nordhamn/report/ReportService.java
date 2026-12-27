package com.nordhamn.report;

import com.nordhamn.report.event.CreditScoreUpdated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final CreditReportRepository reports;
    private final ReportMailer mailer;

    public ReportService(CreditReportRepository reports, ReportMailer mailer) {
        this.reports = reports;
        this.mailer = mailer;
    }

    /** If the same event comes again, we use the saved report and we do not send a second email. */
    public void createAndSend(CreditScoreUpdated event) {
        CreditReport report = reports.findByRequestId(event.requestId())
                .orElseGet(() -> reports.save(new CreditReport(event, suggestionFor(event))));

        if (report.isEmailSent()) {
            log.info("requestId={} report already sent, nothing to do", event.requestId());
            return;
        }
        mailer.send(report);        // if this fails, Kafka gives us the same event again
        report.markEmailSent();
        reports.save(report);
        log.info("requestId={} report {} sent to {}",
                event.requestId(), report.getId(), report.getRequestedBy());
    }

    /** The tool only suggests. The officer takes the final decision. */
    private String suggestionFor(CreditScoreUpdated event) {
        if (!event.bureauDataUsed()) {
            return "The credit bureau did not answer. Please run the check again before you decide.";
        }
        return switch (event.band()) {
            case LOW -> "Low risk. The loan can be approved.";
            case MEDIUM -> "Medium risk. A manager should review it.";
            case HIGH -> "High risk. The loan is not recommended.";
        };
    }
}
