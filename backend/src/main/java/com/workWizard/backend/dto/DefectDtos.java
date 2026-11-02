package com.workWizard.backend.dto;

import com.workWizard.backend.domain.Defect;
import com.workWizard.backend.domain.DefectHistory;
import com.workWizard.backend.domain.DefectStatus;
import com.workWizard.backend.domain.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class DefectDtos {
    public record CreateDefectRequest(
            @NotNull Long componentId,
            @NotBlank String title,
            String description,
            Priority priority) {}

    public record UpdateDefectRequest(String title, String description, Priority priority) {}
    public record StatusRequest(@NotNull DefectStatus status) {}
    public record AssignRequest(@NotNull Long assigneeId) {}

    public record DefectResponse(Long id, String defectNumber, String title, Priority priority,
                                 DefectStatus status, String description, Instant dateCreated,
                                 Long originatorId, Long assigneeId, Long componentId) {
        public static DefectResponse of(Defect d) {
            return new DefectResponse(d.getId(), d.getDefectNumber(), d.getTitle(), d.getPriority(),
                    d.getStatus(), d.getDescription(), d.getDateCreated(),
                    d.getOriginatorId(), d.getAssigneeId(), d.getComponentId());
        }
    }

    public record HistoryResponse(String field, String oldValue, String newValue,
                                  Long changedBy, Instant changedAt) {
        public static HistoryResponse of(DefectHistory h) {
            return new HistoryResponse(h.getField(), h.getOldValue(), h.getNewValue(),
                    h.getChangedBy(), h.getChangedAt());
        }
    }
}
