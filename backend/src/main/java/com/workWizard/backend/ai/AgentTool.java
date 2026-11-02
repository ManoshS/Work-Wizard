package com.workWizard.backend.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.workWizard.backend.domain.Role;
import com.workWizard.backend.domain.User;

import java.util.Set;
import java.util.function.BiFunction;

// One callable action. handler runs the existing service as the given User, so RBAC +
// lifecycle are enforced by the service itself — the tool is just a thin adapter.
public record AgentTool(
        String name,
        String description,
        ObjectNode parametersSchema,
        Set<Role> allowedRoles,
        BiFunction<User, JsonNode, Object> handler) {

    public boolean allowedFor(User u) {
        return allowedRoles.contains(u.getRole());
    }
}
