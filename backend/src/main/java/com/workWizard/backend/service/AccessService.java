package com.workWizard.backend.service;

import com.workWizard.backend.domain.AccessLevel;
import com.workWizard.backend.domain.ComponentAccess;
import com.workWizard.backend.domain.User;
import com.workWizard.backend.repo.ComponentAccessRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// The component-access chokepoint (ARCHITECTURE §6). Reused by Component + Defect services.
@Service
public class AccessService {
    private final ComponentAccessRepository access;

    public AccessService(ComponentAccessRepository access) { this.access = access; }

    public boolean canAccess(User user, Long componentId) {
        return user.getRole() == com.workWizard.backend.domain.Role.ADMIN
                || access.existsByUserIdAndComponentId(user.getId(), componentId);
    }

    public void assertCanAccess(User user, Long componentId) {
        if (!canAccess(user, componentId))
            throw new ForbiddenException("no access to component " + componentId);
    }

    // Id-based check for assignee validation (we only have the target user's id).
    public boolean existsAccess(Long userId, Long componentId) {
        return access.existsByUserIdAndComponentId(userId, componentId);
    }

    public ComponentAccess grant(Long userId, Long componentId, AccessLevel level) {
        ComponentAccess ca = new ComponentAccess();
        ca.setUserId(userId);
        ca.setComponentId(componentId);
        ca.setAccessLevel(level == null ? AccessLevel.WRITE : level);
        return access.save(ca);
    }

    @Transactional
    public void revoke(Long userId, Long componentId) {
        access.deleteByUserIdAndComponentId(userId, componentId);
    }

    public List<ComponentAccess> listForComponent(Long componentId) {
        return access.findByComponentId(componentId);
    }
}
