package com.workWizard.backend.web;

import com.workWizard.backend.domain.Role;
import com.workWizard.backend.dto.UserDtos.CreateUserRequest;
import com.workWizard.backend.dto.UserDtos.UpdateUserRequest;
import com.workWizard.backend.dto.UserDtos.UserResponse;
import com.workWizard.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;

    public UserController(UserService users) { this.users = users; }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse create(@Valid @RequestBody CreateUserRequest req) {
        return UserResponse.of(users.create(req));
    }

    @GetMapping
    public List<UserResponse> search(@RequestParam(required = false) String q,
                                     @RequestParam(required = false) Role role) {
        return users.search(q, role).stream().map(UserResponse::of).toList();
    }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return UserResponse.of(users.get(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse update(@PathVariable Long id, @RequestBody UpdateUserRequest req) {
        return UserResponse.of(users.update(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        users.deactivate(id);
    }
}
