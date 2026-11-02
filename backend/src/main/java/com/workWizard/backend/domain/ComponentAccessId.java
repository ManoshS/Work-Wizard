package com.workWizard.backend.domain;

import java.io.Serializable;
import java.util.Objects;

public class ComponentAccessId implements Serializable {
    private Long userId;
    private Long componentId;

    public ComponentAccessId() {}
    public ComponentAccessId(Long userId, Long componentId) {
        this.userId = userId;
        this.componentId = componentId;
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComponentAccessId that)) return false;
        return Objects.equals(userId, that.userId) && Objects.equals(componentId, that.componentId);
    }
    @Override public int hashCode() { return Objects.hash(userId, componentId); }
}
