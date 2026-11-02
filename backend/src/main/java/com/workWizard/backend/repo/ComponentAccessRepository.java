package com.workWizard.backend.repo;

import com.workWizard.backend.domain.ComponentAccess;
import com.workWizard.backend.domain.ComponentAccessId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComponentAccessRepository extends JpaRepository<ComponentAccess, ComponentAccessId> {
    boolean existsByUserIdAndComponentId(Long userId, Long componentId);
    List<ComponentAccess> findByComponentId(Long componentId);
    void deleteByUserIdAndComponentId(Long userId, Long componentId);
}
