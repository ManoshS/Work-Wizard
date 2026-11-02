package com.workWizard.backend.domain;

import java.util.Map;
import java.util.Set;

public enum DefectStatus {
    NEW, ASSIGNED, OPEN, FIXED, VERIFIED, CLOSED;

    // Lifecycle per ARCHITECTURE.md §7. Allowed target states from each state.
    private static final Map<DefectStatus, Set<DefectStatus>> ALLOWED = Map.of(
            NEW, Set.of(ASSIGNED),
            ASSIGNED, Set.of(OPEN),
            OPEN, Set.of(FIXED),
            FIXED, Set.of(VERIFIED, OPEN),      // verify or reopen
            VERIFIED, Set.of(CLOSED, OPEN),     // close or reopen
            CLOSED, Set.of(OPEN)                // reopen
    );

    public boolean canTransitionTo(DefectStatus target) {
        return ALLOWED.getOrDefault(this, Set.of()).contains(target);
    }
}
