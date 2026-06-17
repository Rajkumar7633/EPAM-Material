package com.epam.edp.demo.config;

import com.epam.edp.demo.domain.PrivilegeType;
import com.epam.edp.demo.domain.PrivilegedEmail;
import com.epam.edp.demo.repository.PrivilegedEmailRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds the Travel Agent email allowlist when the collection is empty.
 * Emails are configured via app.privileged-emails.travel-agents (overridable
 * in production with the APP_TRAVEL_AGENT_EMAILS environment variable).
 */
@Component
@Order(0)
@ConditionalOnProperty(name = "app.privileged-emails.seed-enabled", havingValue = "true")
public class PrivilegedEmailSeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PrivilegedEmailSeedRunner.class);

    private final PrivilegedEmailRepository privilegedEmailRepository;
    private final List<String> travelAgentEmails;

    public PrivilegedEmailSeedRunner(
            PrivilegedEmailRepository privilegedEmailRepository,
            @Value("#{'${app.privileged-emails.travel-agents}'.split(',')}") List<String> travelAgentEmails) {
        this.privilegedEmailRepository = privilegedEmailRepository;
        this.travelAgentEmails = List.copyOf(travelAgentEmails);
    }

    @Override
    @SuppressWarnings("squid:S1172")
    public void run(ApplicationArguments args) {
        runWithRetry(3, 500);
    }

    private void runWithRetry(int maxAttempts, long delayMs) {
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                travelAgentEmails.stream()
                        .map(String::trim)
                        .filter(e -> !e.isEmpty())
                        .filter(email -> privilegedEmailRepository
                                .findByEmailIgnoreCaseAndPrivilegeType(email, PrivilegeType.TRAVEL_AGENT)
                                .isEmpty())
                        .forEach(email -> privilegedEmailRepository.save(
                                new PrivilegedEmail(email, PrivilegeType.TRAVEL_AGENT)));
                return;
            } catch (Exception e) {
                if (attempt == maxAttempts) {
                    log.warn("Privileged email seeding failed after {} attempts — will retry on next startup: {}", maxAttempts, e.getMessage());
                } else {
                    log.warn("Privileged email seeding attempt {}/{} failed ({}), retrying in {}ms...", attempt, maxAttempts, e.getMessage(), delayMs);
                    try { Thread.sleep(delayMs); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return; }
                }
            }
        }
    }
}
