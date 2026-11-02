package com.workWizard.backend.dto;

import com.workWizard.backend.domain.AccessLevel;
import com.workWizard.backend.domain.Component;
import com.workWizard.backend.domain.ComponentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ComponentDtos {
    public record CreateComponentRequest(@NotBlank String name, String description) {}
    public record StatusRequest(@NotNull ComponentStatus status) {}
    public record GrantAccessRequest(@NotNull Long userId, AccessLevel accessLevel) {}

    public record ComponentResponse(Long id, String name, String description,
                                    ComponentStatus status, Long createdBy) {
        public static ComponentResponse of(Component c) {
            return new ComponentResponse(c.getId(), c.getName(), c.getDescription(),
                    c.getStatus(), c.getCreatedBy());
        }
    }
}
