package com.hariom.noticeboard.config;

import com.hariom.noticeboard.repo.UserRepository;
import com.hariom.noticeboard.service.AuditService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/** Brute-force defence: 5 bad passwords lock the account for 15 minutes. Everything is audited. */
@Component
public class AuthEvents {
    private static final int MAX_ATTEMPTS = 5;
    private final UserRepository users;
    private final AuditService audit;

    public AuthEvents(UserRepository users, AuditService audit) {
        this.users = users;
        this.audit = audit;
    }

    @EventListener @Transactional
    public void onFailure(AuthenticationFailureBadCredentialsEvent e) {
        String name = String.valueOf(e.getAuthentication().getName());
        users.findByUsername(name).ifPresent(u -> {
            u.setFailedAttempts(u.getFailedAttempts() + 1);
            if (u.getFailedAttempts() >= MAX_ATTEMPTS) {
                u.setLockedUntil(LocalDateTime.now().plusMinutes(15));
                u.setFailedAttempts(0);
                audit.log(name, "ACCOUNT_LOCKED", "Too many failed logins");
            }
        });
        audit.log(name, "LOGIN_FAILED", "Bad credentials");
    }

    @EventListener @Transactional
    public void onSuccess(AuthenticationSuccessEvent e) {
        String name = e.getAuthentication().getName();
        users.findByUsername(name).ifPresent(u -> { u.setFailedAttempts(0); u.setLockedUntil(null); });
        audit.log(name, "LOGIN", "Signed in");
    }
}
