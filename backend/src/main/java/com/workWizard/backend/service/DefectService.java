package com.workWizard.backend.service;

import com.workWizard.backend.domain.*;
import com.workWizard.backend.dto.DefectDtos.CreateDefectRequest;
import com.workWizard.backend.dto.DefectDtos.UpdateDefectRequest;
import com.workWizard.backend.repo.DefectHistoryRepository;
import com.workWizard.backend.repo.DefectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class DefectService {
    private final DefectRepository defects;
    private final DefectHistoryRepository history;
    private final AccessService access;
    private final ComponentService components;
    private final NotificationService notify;

    public DefectService(DefectRepository defects, DefectHistoryRepository history,
                         AccessService access, ComponentService components,
                         NotificationService notify) {
        this.defects = defects;
        this.history = history;
        this.access = access;
        this.components = components;
        this.notify = notify;
    }

    @Transactional
    public Defect create(User caller, CreateDefectRequest req) {
        access.assertCanAccess(caller, req.componentId());
        Component c = components.get(caller, req.componentId());
        if (c.getStatus() == ComponentStatus.CLOSED)
            throw new IllegalStateException("cannot create defect on a CLOSED component");

        Defect d = new Defect();
        d.setComponentId(req.componentId());
        d.setTitle(req.title());
        d.setDescription(req.description());
        d.setPriority(req.priority() == null ? Priority.MEDIUM : req.priority());
        d.setStatus(DefectStatus.NEW);
        d.setOriginatorId(caller.getId());
        d.setDefectNumber("PENDING");           // replaced after id is generated
        Defect saved = defects.save(d);          // generates id
        saved.setDefectNumber("DEF-" + (1000 + saved.getId()));
        return defects.save(saved);
    }

    public List<Defect> search(User caller, String number, DefectStatus status,
                               Priority priority, Long assigneeId, Long componentId) {
        return caller.getRole() == Role.ADMIN
                ? defects.searchAll(number, status, priority, assigneeId, componentId)
                : defects.searchForUser(caller.getId(), number, status, priority, assigneeId, componentId);
    }

    public List<Defect> assignedTo(User caller) {
        return defects.findByAssigneeId(caller.getId());
    }

    public Defect get(User caller, Long id) {
        Defect d = load(id);
        access.assertCanAccess(caller, d.getComponentId());
        return d;
    }

    @Transactional
    public Defect update(User caller, Long id, UpdateDefectRequest req) {
        Defect d = get(caller, id);
        if (req.title() != null) { log(d, caller, "title", d.getTitle(), req.title()); d.setTitle(req.title()); }
        if (req.description() != null) { log(d, caller, "description", d.getDescription(), req.description()); d.setDescription(req.description()); }
        if (req.priority() != null) { log(d, caller, "priority", str(d.getPriority()), req.priority().name()); d.setPriority(req.priority()); }
        return defects.save(d);
    }

    @Transactional
    public Defect changeStatus(User caller, Long id, DefectStatus target) {
        Defect d = get(caller, id);
        DefectStatus from = d.getStatus();
        if (from == target) return d;
        if (!from.canTransitionTo(target))
            throw new IllegalStateException("invalid transition " + from + " -> " + target);
        log(d, caller, "status", from.name(), target.name());
        d.setStatus(target);
        Defect saved = defects.save(d);
        notify.defectStatusChanged(saved.getDefectNumber(), from.name(), target.name());
        return saved;
    }

    @Transactional
    public Defect assign(User caller, Long id, Long assigneeId) {
        Defect d = get(caller, id);
        // Assignee must also have access to the component (SRS FR-3).
        if (!access.existsAccess(assigneeId, d.getComponentId()))
            throw new ForbiddenException("assignee lacks access to the component");
        log(d, caller, "assignee", str(d.getAssigneeId()), str(assigneeId));
        d.setAssigneeId(assigneeId);
        if (d.getStatus() == DefectStatus.NEW) d.setStatus(DefectStatus.ASSIGNED);
        Defect saved = defects.save(d);
        notify.defectAssigned(saved.getDefectNumber(), assigneeId);
        return saved;
    }

    public List<DefectHistory> history(User caller, Long id) {
        get(caller, id); // access check
        return history.findByDefectIdOrderByChangedAtAsc(id);
    }

    private Defect load(Long id) {
        return defects.findById(id).orElseThrow(() -> new NotFoundException("defect"));
    }

    private void log(Defect d, User by, String field, String oldV, String newV) {
        if (Objects.equals(oldV, newV)) return;
        DefectHistory h = new DefectHistory();
        h.setDefectId(d.getId());
        h.setChangedBy(by.getId());
        h.setField(field);
        h.setOldValue(oldV);
        h.setNewValue(newV);
        history.save(h);
    }

    private static String str(Object o) { return o == null ? null : o.toString(); }
}
