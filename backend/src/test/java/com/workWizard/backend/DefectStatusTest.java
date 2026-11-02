package com.workWizard.backend;

import org.junit.jupiter.api.Test;

import static com.workWizard.backend.domain.DefectStatus.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Guards the defect lifecycle state machine (ARCHITECTURE §7).
class DefectStatusTest {

    @Test
    void validTransitions() {
        assertTrue(NEW.canTransitionTo(ASSIGNED));
        assertTrue(ASSIGNED.canTransitionTo(OPEN));
        assertTrue(OPEN.canTransitionTo(FIXED));
        assertTrue(FIXED.canTransitionTo(VERIFIED));
        assertTrue(VERIFIED.canTransitionTo(CLOSED));
        // reopen paths
        assertTrue(FIXED.canTransitionTo(OPEN));
        assertTrue(VERIFIED.canTransitionTo(OPEN));
        assertTrue(CLOSED.canTransitionTo(OPEN));
    }

    @Test
    void invalidTransitions() {
        assertFalse(NEW.canTransitionTo(CLOSED));      // can't skip the chain
        assertFalse(OPEN.canTransitionTo(CLOSED));      // close only from FIXED/VERIFIED
        assertFalse(ASSIGNED.canTransitionTo(FIXED));
        assertFalse(CLOSED.canTransitionTo(CLOSED));
    }
}
