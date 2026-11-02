package com.workWizard.backend.service;

import com.workWizard.backend.domain.User;
import com.workWizard.backend.dto.UserDtos.LoginRequest;
import com.workWizard.backend.repo.UserRepository;
import com.workWizard.backend.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AuthenticationManager authManager;
    private final JwtService jwt;
    private final UserRepository users;

    public AuthService(AuthenticationManager authManager, JwtService jwt, UserRepository users) {
        this.authManager = authManager;
        this.jwt = jwt;
        this.users = users;
    }

    public String login(LoginRequest req) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        User u = users.findByUsername(req.username()).orElseThrow();
        return jwt.issue(u.getUsername(), u.getRole().name());
    }

    // Stateless refresh: re-issue for the already-authenticated caller.
    public String refresh(String username) {
        User u = users.findByUsername(username).orElseThrow();
        return jwt.issue(u.getUsername(), u.getRole().name());
    }
}
