package com.workWizard.backend.service;

import com.workWizard.backend.domain.AccessLevel;
import com.workWizard.backend.domain.ComponentAccess;
import com.workWizard.backend.domain.Role;
import com.workWizard.backend.domain.User;
import com.workWizard.backend.repo.ComponentAccessRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccessServiceTest {

    @Mock ComponentAccessRepository access;
    @InjectMocks AccessService service;

    private User user(Role role, Long id) {
        User u = new User();
        u.setId(id);
        u.setRole(role);
        return u;
    }

    @Test
    void adminAccessesAnyComponentWithoutAccessRow() {
        assertTrue(service.canAccess(user(Role.ADMIN, 1L), 99L));
        verifyNoInteractions(access);
    }

    @Test
    void nonAdminNeedsAccessRow() {
        when(access.existsByUserIdAndComponentId(2L, 99L)).thenReturn(false);
        assertFalse(service.canAccess(user(Role.DEVELOPER, 2L), 99L));
    }

    @Test
    void assertCanAccessThrowsForbiddenWhenDenied() {
        when(access.existsByUserIdAndComponentId(2L, 99L)).thenReturn(false);
        assertThrows(ForbiddenException.class,
                () -> service.assertCanAccess(user(Role.DEVELOPER, 2L), 99L));
    }

    @Test
    void grantDefaultsToWriteWhenLevelNull() {
        when(access.save(any(ComponentAccess.class))).thenAnswer(inv -> inv.getArgument(0));
        ArgumentCaptor<ComponentAccess> cap = ArgumentCaptor.forClass(ComponentAccess.class);

        service.grant(2L, 99L, null);

        verify(access).save(cap.capture());
        assertEquals(AccessLevel.WRITE, cap.getValue().getAccessLevel());
    }
}
