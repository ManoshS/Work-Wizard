package com.workWizard.backend.web;

import com.workWizard.backend.domain.ComponentStatus;
import com.workWizard.backend.dto.ComponentDtos.*;
import com.workWizard.backend.security.CurrentUser;
import com.workWizard.backend.service.ComponentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/components")
public class ComponentController {
    private final ComponentService components;
    private final CurrentUser currentUser;

    public ComponentController(ComponentService components, CurrentUser currentUser) {
        this.components = components;
        this.currentUser = currentUser;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMPONENT_ADMIN')")
    public ComponentResponse create(@Valid @RequestBody CreateComponentRequest req) {
        return ComponentResponse.of(components.create(req, currentUser.get()));
    }

    @GetMapping
    public List<ComponentResponse> search(@RequestParam(required = false) String q,
                                          @RequestParam(required = false) ComponentStatus status) {
        return components.search(currentUser.get(), q, status).stream()
                .map(ComponentResponse::of).toList();
    }

    @GetMapping("/{id}")
    public ComponentResponse get(@PathVariable Long id) {
        return ComponentResponse.of(components.get(currentUser.get(), id));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','COMPONENT_ADMIN')")
    public ComponentResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        return ComponentResponse.of(components.changeStatus(currentUser.get(), id, req.status()));
    }

    @PostMapping("/{id}/access")
    @PreAuthorize("hasAnyRole('ADMIN','COMPONENT_ADMIN')")
    public void grant(@PathVariable Long id, @Valid @RequestBody GrantAccessRequest req) {
        components.grantAccess(currentUser.get(), id, req.userId(), req.accessLevel());
    }

    @DeleteMapping("/{id}/access/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','COMPONENT_ADMIN')")
    public void revoke(@PathVariable Long id, @PathVariable Long userId) {
        components.revokeAccess(currentUser.get(), id, userId);
    }
}
