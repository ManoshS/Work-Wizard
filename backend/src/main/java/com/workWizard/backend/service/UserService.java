package com.workWizard.backend.service;

import com.workWizard.backend.domain.Role;
import com.workWizard.backend.domain.User;
import com.workWizard.backend.dto.UserDtos.CreateUserRequest;
import com.workWizard.backend.dto.UserDtos.UpdateUserRequest;
import com.workWizard.backend.repo.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public User create(CreateUserRequest req) {
        if (users.findByUsername(req.username()).isPresent())
            throw new IllegalArgumentException("username already exists");
        User u = new User();
        u.setUsername(req.username());
        u.setEmail(req.email());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRole(req.role());
        u.setActive(true);
        return users.save(u);
    }

    public List<User> search(String q, Role role) { return users.search(q, role); }

    public User get(Long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("user"));
    }

    public User update(Long id, UpdateUserRequest req) {
        User u = get(id);
        if (req.role() != null) u.setRole(req.role());
        if (req.active() != null) u.setActive(req.active());
        return users.save(u);
    }

    // Soft delete — preserves defect FK/history (ARCHITECTURE §9).
    public void deactivate(Long id) {
        User u = get(id);
        u.setActive(false);
        users.save(u);
    }
}
