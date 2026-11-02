package com.workWizard.backend.web;

import com.workWizard.backend.domain.DefectStatus;
import com.workWizard.backend.domain.Priority;
import com.workWizard.backend.dto.DefectDtos.*;
import com.workWizard.backend.security.CurrentUser;
import com.workWizard.backend.service.DefectService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/defects")
public class DefectController {
    private final DefectService defects;
    private final CurrentUser currentUser;

    public DefectController(DefectService defects, CurrentUser currentUser) {
        this.defects = defects;
        this.currentUser = currentUser;
    }

    @PostMapping
    public DefectResponse create(@Valid @RequestBody CreateDefectRequest req) {
        return DefectResponse.of(defects.create(currentUser.get(), req));
    }

    @GetMapping
    public List<DefectResponse> search(@RequestParam(required = false) String number,
                                       @RequestParam(required = false) DefectStatus status,
                                       @RequestParam(required = false) Priority priority,
                                       @RequestParam(required = false) Long assignee,
                                       @RequestParam(required = false) Long component) {
        return defects.search(currentUser.get(), number, status, priority, assignee, component)
                .stream().map(DefectResponse::of).toList();
    }

    @GetMapping("/assigned-to-me")
    public List<DefectResponse> assignedToMe() {
        return defects.assignedTo(currentUser.get()).stream().map(DefectResponse::of).toList();
    }

    @GetMapping("/{id}")
    public DefectResponse get(@PathVariable Long id) {
        return DefectResponse.of(defects.get(currentUser.get(), id));
    }

    @PutMapping("/{id}")
    public DefectResponse update(@PathVariable Long id, @RequestBody UpdateDefectRequest req) {
        return DefectResponse.of(defects.update(currentUser.get(), id, req));
    }

    @PutMapping("/{id}/status")
    public DefectResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        return DefectResponse.of(defects.changeStatus(currentUser.get(), id, req.status()));
    }

    @PutMapping("/{id}/assignee")
    public DefectResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest req) {
        return DefectResponse.of(defects.assign(currentUser.get(), id, req.assigneeId()));
    }

    @GetMapping("/{id}/history")
    public List<HistoryResponse> history(@PathVariable Long id) {
        return defects.history(currentUser.get(), id).stream().map(HistoryResponse::of).toList();
    }
}
