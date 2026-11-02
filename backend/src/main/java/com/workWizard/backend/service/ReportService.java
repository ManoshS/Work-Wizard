package com.workWizard.backend.service;

import com.workWizard.backend.domain.Defect;
import com.workWizard.backend.domain.User;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ReportService {
    private final DefectService defects;

    public ReportService(DefectService defects) { this.defects = defects; }

    // Grouped counts over the caller's accessible defects. groupBy: status|priority|component.
    public Map<String, Long> defectReport(User caller, String groupBy, Long componentId) {
        var list = defects.search(caller, null, null, null, null, componentId);
        Map<String, Long> out = new LinkedHashMap<>();
        for (Defect d : list) out.merge(key(d, groupBy), 1L, Long::sum);
        return out;
    }

    private String key(Defect d, String groupBy) {
        return switch (groupBy == null ? "status" : groupBy.toLowerCase()) {
            case "priority" -> d.getPriority().name();
            case "component" -> "component-" + d.getComponentId();
            default -> d.getStatus().name();
        };
    }
}
