package com.workWizard.backend.service;

// Thrown when a user lacks component access (service-layer chokepoint). Maps to 403.
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String msg) { super(msg); }
}
