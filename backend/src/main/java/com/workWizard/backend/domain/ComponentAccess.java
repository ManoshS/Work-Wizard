package com.workWizard.backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "component_access")
@IdClass(ComponentAccessId.class)
@Getter
@Setter
public class ComponentAccess {
    @Id
    @Column(name = "user_id")
    private Long userId;

    @Id
    @Column(name = "component_id")
    private Long componentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_level", nullable = false)
    private AccessLevel accessLevel = AccessLevel.WRITE;
}
