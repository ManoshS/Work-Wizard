package com.workWizard.backend.service;

import com.workWizard.backend.domain.Role;
import com.workWizard.backend.domain.User;
import com.workWizard.backend.dto.UserDtos.CreateUserRequest;
import com.workWizard.backend.dto.UserDtos.UpdateUserRequest;
import com.workWizard.backend.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository users;
    @Mock PasswordEncoder encoder;
    @InjectMocks UserService service;

    @Test
    void createRejectsDuplicateUsername() {
        when(users.findByUsername("bob")).thenReturn(Optional.of(new User()));
        CreateUserRequest req = new CreateUserRequest("bob", "b@x.com", "pw", Role.DEVELOPER);
        assertThrows(IllegalArgumentException.class, () -> service.create(req));
        verify(users, never()).save(any());
    }

    @Test
    void createEncodesPasswordAndActivates() {
        when(users.findByUsername("bob")).thenReturn(Optional.empty());
        when(encoder.encode("pw")).thenReturn("hashed");
        when(users.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User u = service.create(new CreateUserRequest("bob", "b@x.com", "pw", Role.DEVELOPER));

        assertEquals("hashed", u.getPasswordHash());
        assertTrue(u.isActive());
        assertEquals(Role.DEVELOPER, u.getRole());
    }

    @Test
    void getThrowsWhenMissing() {
        when(users.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.get(99L));
    }

    @Test
    void updateAppliesOnlyNonNullFields() {
        User existing = new User();
        existing.setRole(Role.DEVELOPER);
        existing.setActive(true);
        when(users.findById(1L)).thenReturn(Optional.of(existing));
        when(users.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User u = service.update(1L, new UpdateUserRequest(Role.ADMIN, null));

        assertEquals(Role.ADMIN, u.getRole());
        assertTrue(u.isActive()); // unchanged — request field was null
    }

    @Test
    void deactivateSoftDeletes() {
        User existing = new User();
        existing.setActive(true);
        when(users.findById(1L)).thenReturn(Optional.of(existing));

        service.deactivate(1L);

        assertFalse(existing.isActive());
        verify(users).save(existing);
    }
}
