package com.workWizard.backend.service;

import com.workWizard.backend.domain.*;
import com.workWizard.backend.dto.DefectDtos.CreateDefectRequest;
import com.workWizard.backend.repo.DefectHistoryRepository;
import com.workWizard.backend.repo.DefectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefectServiceTest {

    @Mock DefectRepository defects;
    @Mock DefectHistoryRepository history;
    @Mock AccessService access;
    @Mock ComponentService components;
    @Mock NotificationService notify;
    @InjectMocks DefectService service;

    User caller;
    Component component;

    @BeforeEach
    void setup() {
        caller = new User();
        caller.setId(1L);
        caller.setRole(Role.DEVELOPER);
        component = new Component();
        component.setId(10L);
        component.setStatus(ComponentStatus.ACTIVE);
    }

    private Defect saved(Long id, DefectStatus status) {
        Defect d = new Defect();
        d.setId(id);
        d.setComponentId(10L);
        d.setStatus(status);
        d.setDefectNumber("DEF-" + (1000 + id));
        return d;
    }

    @Test
    void createDefaultsPriorityAndAssignsDefectNumber() {
        when(components.get(caller, 10L)).thenReturn(component);
        // first save generates the id, second save persists the number
        when(defects.save(any(Defect.class))).thenAnswer(inv -> {
            Defect d = inv.getArgument(0);
            if (d.getId() == null) d.setId(5L);
            return d;
        });

        CreateDefectRequest req = new CreateDefectRequest(10L, "boom", "desc", null);
        Defect result = service.create(caller, req);

        assertEquals(Priority.MEDIUM, result.getPriority());
        assertEquals(DefectStatus.NEW, result.getStatus());
        assertEquals("DEF-1005", result.getDefectNumber());
        verify(access).assertCanAccess(caller, 10L);
    }

    @Test
    void createRejectsClosedComponent() {
        component.setStatus(ComponentStatus.CLOSED);
        when(components.get(caller, 10L)).thenReturn(component);

        CreateDefectRequest req = new CreateDefectRequest(10L, "boom", "desc", Priority.HIGH);
        assertThrows(IllegalStateException.class, () -> service.create(caller, req));
        verify(defects, never()).save(any());
    }

    @Test
    void changeStatusIsIdempotentWhenUnchanged() {
        Defect d = saved(5L, DefectStatus.OPEN);
        when(defects.findById(5L)).thenReturn(Optional.of(d));

        Defect result = service.changeStatus(caller, 5L, DefectStatus.OPEN);

        assertSame(d, result);
        verify(defects, never()).save(any());
        verifyNoInteractions(notify);
    }

    @Test
    void changeStatusRejectsInvalidTransition() {
        Defect d = saved(5L, DefectStatus.NEW);
        when(defects.findById(5L)).thenReturn(Optional.of(d));

        assertThrows(IllegalStateException.class,
                () -> service.changeStatus(caller, 5L, DefectStatus.CLOSED));
    }

    @Test
    void changeStatusLogsAndNotifiesOnValidTransition() {
        Defect d = saved(5L, DefectStatus.NEW);
        when(defects.findById(5L)).thenReturn(Optional.of(d));
        when(defects.save(any(Defect.class))).thenAnswer(inv -> inv.getArgument(0));

        Defect result = service.changeStatus(caller, 5L, DefectStatus.ASSIGNED);

        assertEquals(DefectStatus.ASSIGNED, result.getStatus());
        verify(history).save(any(DefectHistory.class));
        verify(notify).defectStatusChanged("DEF-1005", "NEW", "ASSIGNED");
    }

    @Test
    void assignMovesNewToAssignedAndNotifies() {
        Defect d = saved(5L, DefectStatus.NEW);
        when(defects.findById(5L)).thenReturn(Optional.of(d));
        when(defects.save(any(Defect.class))).thenAnswer(inv -> inv.getArgument(0));

        Defect result = service.assign(caller, 5L, 42L);

        assertEquals(42L, result.getAssigneeId());
        assertEquals(DefectStatus.ASSIGNED, result.getStatus());
        verify(notify).defectAssigned("DEF-1005", 42L);
    }

    @Test
    void getThrowsWhenMissing() {
        when(defects.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.get(caller, 99L));
    }
}
