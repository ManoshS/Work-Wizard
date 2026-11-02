package com.workWizard.backend.security;

import com.workWizard.backend.domain.Role;
import com.workWizard.backend.domain.User;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    public User get() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ((AppUserDetails) principal).user();
    }

    public Long id() { return get().getId(); }

    public boolean isAdmin() { return get().getRole() == Role.ADMIN; }
}
