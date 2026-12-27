package com.nordhamn.report;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class ReportMailer {

    private final JavaMailSender mailSender;

    public ReportMailer(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void send(CreditReport report) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom("credit-tool@nordhamn.example");
        mail.setTo(report.getRequestedBy());
        mail.setSubject("Credit report for customer " + report.getCustomerId());
        // the email has no name and no personal number of the customer
        mail.setText("""
                Score: %d (%s risk)
                Suggestion: %s

                Reasons:
                %s
                """.formatted(report.getScore(), report.getBand(), report.getSuggestion(),
                String.join("\n", report.getReasons())));
        mailSender.send(mail);
    }
}
