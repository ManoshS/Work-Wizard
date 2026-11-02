package com.workWizard.backend.repo;

import com.workWizard.backend.domain.Defect;
import com.workWizard.backend.domain.DefectStatus;
import com.workWizard.backend.domain.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DefectRepository extends JpaRepository<Defect, Long> {

    List<Defect> findByAssigneeId(Long assigneeId);

    // Admin search: all defects, filters optional.
    @Query("""
        select d from Defect d
        where (:number is null or lower(d.defectNumber) like lower(concat('%', cast(:number as string), '%')))
          and (:status is null or d.status = :status)
          and (:priority is null or d.priority = :priority)
          and (:assigneeId is null or d.assigneeId = :assigneeId)
          and (:componentId is null or d.componentId = :componentId)
        """)
    List<Defect> searchAll(@Param("number") String number,
                           @Param("status") DefectStatus status,
                           @Param("priority") Priority priority,
                           @Param("assigneeId") Long assigneeId,
                           @Param("componentId") Long componentId);

    // Non-admin: restricted to components the user can access.
    @Query("""
        select d from Defect d
        where d.componentId in (select ca.componentId from ComponentAccess ca where ca.userId = :userId)
          and (:number is null or lower(d.defectNumber) like lower(concat('%', cast(:number as string), '%')))
          and (:status is null or d.status = :status)
          and (:priority is null or d.priority = :priority)
          and (:assigneeId is null or d.assigneeId = :assigneeId)
          and (:componentId is null or d.componentId = :componentId)
        """)
    List<Defect> searchForUser(@Param("userId") Long userId,
                               @Param("number") String number,
                               @Param("status") DefectStatus status,
                               @Param("priority") Priority priority,
                               @Param("assigneeId") Long assigneeId,
                               @Param("componentId") Long componentId);
}
