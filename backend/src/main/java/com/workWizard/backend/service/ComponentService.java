package com.workWizard.backend.service;

import com.workWizard.backend.domain.*;
import com.workWizard.backend.dto.ComponentDtos.CreateComponentRequest;
import com.workWizard.backend.repo.ComponentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ComponentService {
    private final ComponentRepository components;
    private final AccessService access;

    public ComponentService(ComponentRepository components, AccessService access) {
        this.components = components;
        this.access = access;
    }

    public Component create(CreateComponentRequest req, User creator) {
        Component c = new Component();
        c.setName(req.name());
        c.setDescription(req.description());
        c.setStatus(ComponentStatus.ACTIVE);
        c.setCreatedBy(creator.getId());
        Component saved = components.save(c);
        // Creator gets access to their own component.
        access.grant(creator.getId(), saved.getId(), AccessLevel.WRITE);
        return saved;
    }

    public List<Component> search(User caller, String q, ComponentStatus status) {
        return caller.getRole() == Role.ADMIN
                ? components.searchAll(q, status)
                : components.searchForUser(caller.getId(), q, status);
    }

    public Component get(User caller, Long id) {
        Component c = components.findById(id).orElseThrow(() -> new NotFoundException("component"));
        access.assertCanAccess(caller, id);
        return c;
    }

    public Component changeStatus(User caller, Long id, ComponentStatus status) {
        Component c = components.findById(id).orElseThrow(() -> new NotFoundException("component"));
        assertOwnerOrAdmin(caller, c);
        c.setStatus(status);
        return components.save(c);
    }

    public void grantAccess(User caller, Long componentId, Long userId, AccessLevel level) {
        Component c = components.findById(componentId).orElseThrow(() -> new NotFoundException("component"));
        assertOwnerOrAdmin(caller, c);
        access.grant(userId, componentId, level);
    }

    public void revokeAccess(User caller, Long componentId, Long userId) {
        Component c = components.findById(componentId).orElseThrow(() -> new NotFoundException("component"));
        assertOwnerOrAdmin(caller, c);
        access.revoke(userId, componentId);
    }

    // Admin unrestricted; Component Admin limited to components they created (SRS FR-2).
    private void assertOwnerOrAdmin(User caller, Component c) {
        if (caller.getRole() == Role.ADMIN) return;
        if (caller.getRole() == Role.COMPONENT_ADMIN && c.getCreatedBy().equals(caller.getId())) return;
        throw new ForbiddenException("only admin or the component's creator may manage it");
    }
}
