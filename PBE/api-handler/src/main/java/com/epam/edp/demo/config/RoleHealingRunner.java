package com.epam.edp.demo.config;

import com.epam.edp.demo.domain.PrivilegeType;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.repository.PrivilegedEmailRepository;
import com.epam.edp.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Corrects users who registered before the privileged-email allowlist was seeded.
 * Runs after PrivilegedEmailSeedRunner (@Order 0) so the allowlist is ready.
 */
@Component
@Order(1)
@ConditionalOnProperty(name = "app.privileged-emails.seed-enabled", havingValue = "true")
public class RoleHealingRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(RoleHealingRunner.class);

    private final UserRepository userRepository;
    private final PrivilegedEmailRepository privilegedEmailRepository;

    public RoleHealingRunner(UserRepository userRepository,
                             PrivilegedEmailRepository privilegedEmailRepository) {
        this.userRepository = userRepository;
        this.privilegedEmailRepository = privilegedEmailRepository;
    }

    @Override
    @SuppressWarnings("squid:S1172")
    public void run(ApplicationArguments args) {
        try {
            for (User user : userRepository.findByRole(Role.CUSTOMER)) {
                boolean shouldBeAgent = privilegedEmailRepository
                        .findByEmailIgnoreCaseAndPrivilegeType(user.getEmail(), PrivilegeType.TRAVEL_AGENT)
                        .isPresent();
                if (shouldBeAgent) {
                    user.setRole(Role.TRAVEL_AGENT);
                    userRepository.save(user);
                }
            }
        } catch (Exception e) {
            log.warn("Role healing skipped due to transient error — will retry on next startup: {}", e.getMessage());
        }
    }
}
