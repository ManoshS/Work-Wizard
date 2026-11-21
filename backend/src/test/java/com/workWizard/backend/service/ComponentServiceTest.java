package com.workWizard.backend.service;

import com.workWizard.backend.domain.*;
import com.workWizard.backend.repo.ComponentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComponentServiceTest {

    @Mock ComponentRepository components;
    @Mock AccessService access;
    @InjectMocks ComponentService service;

    private User user(Role role, Long id) {
        User u = new User();
        u.setId(id);
        u.setRole(role);
        return u;
    }

    private Component component(Long createdBy) {
        Component c = new Component();
        c.setId(10L);
        c.setCreatedBy(createdBy);
        c.setStatus(ComponentStatus.ACTIVE);
        return c;
    }

    @Test
    void getThrowsWhenMissing() {
        when(components.findById(10L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.get(user(Role.ADMIN, 1L), 10L));
    }

    @Test
    void adminMayChangeStatusOfAnyComponent() {
        Component c = component(999L); // created by someone else
        when(components.findById(10L)).thenReturn(Optional.of(c));
        when(components.save(c)).thenReturn(c);

        Component result = service.changeStatus(user(Role.ADMIN, 1L), 10L, ComponentStatus.CLOSED);

        assertEquals(ComponentStatus.CLOSED, result.getStatus());
    }

    @Test
    void componentAdminMayManageOwnComponent() {
        Component c = component(1L); // created by the caller
        when(components.findById(10L)).thenReturn(Optional.of(c));
        when(components.save(c)).thenReturn(c);

        assertDoesNotThrow(() ->
                service.changeStatus(user(Role.COMPONENT_ADMIN, 1L), 10L, ComponentStatus.CLOSED));
    }

    @Test
    void componentAdminCannotManageOthersComponent() {
        Component c = component(999L); // created by someone else
        when(components.findById(10L)).thenReturn(Optional.of(c));

        assertThrows(ForbiddenException.class, () ->
                service.changeStatus(user(Role.COMPONENT_ADMIN, 1L), 10L, ComponentStatus.CLOSED));
    }

    @Test
    void createGrantsCreatorAccess() {
        when(components.save(any(Component.class))).thenAnswer(inv -> {
            Component c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });
        User creator = user(Role.COMPONENT_ADMIN, 7L);

        service.create(new com.workWizard.backend.dto.ComponentDtos.CreateComponentRequest("ui", "desc"), creator);

        verify(access).grant(7L, 10L, AccessLevel.WRITE);
    }
}
