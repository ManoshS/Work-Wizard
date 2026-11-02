package com.workWizard.backend.repo;

import com.workWizard.backend.domain.Component;
import com.workWizard.backend.domain.ComponentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ComponentRepository extends JpaRepository<Component, Long> {

    @Query("""
        select c from Component c
        where (:q is null or lower(c.name) like lower(concat('%', cast(:q as string), '%')))
          and (:status is null or c.status = :status)
        """)
    List<Component> searchAll(@Param("q") String q, @Param("status") ComponentStatus status);

    // Non-admin: only components the user has an access row for.
    @Query("""
        select c from Component c
        where c.id in (select ca.componentId from ComponentAccess ca where ca.userId = :userId)
          and (:q is null or lower(c.name) like lower(concat('%', cast(:q as string), '%')))
          and (:status is null or c.status = :status)
        """)
    List<Component> searchForUser(@Param("userId") Long userId,
                                  @Param("q") String q,
                                  @Param("status") ComponentStatus status);
}
