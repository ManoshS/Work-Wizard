package com.workWizard.backend.repo;

import com.workWizard.backend.domain.DefectHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DefectHistoryRepository extends JpaRepository<DefectHistory, Long> {
    List<DefectHistory> findByDefectIdOrderByChangedAtAsc(Long defectId);
}
