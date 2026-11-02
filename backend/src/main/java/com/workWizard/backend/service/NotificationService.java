package com.workWizard.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

// ponytail: logger stub. Wire real SMTP in the deferred notifications/AI phase.
@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public void defectAssigned(String defectNumber, Long assigneeId) {
        log.info("NOTIFY: defect {} assigned to user {}", defectNumber, assigneeId);
    }

    public void defectStatusChanged(String defectNumber, String from, String to) {
        log.info("NOTIFY: defect {} status {} -> {}", defectNumber, from, to);
    }
}
