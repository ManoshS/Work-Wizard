package com.workWizard.backend.web;

import com.workWizard.backend.dto.UserDtos.LoginRequest;
import com.workWizard.backend.dto.UserDtos.TokenResponse;
import com.workWizard.backend.security.CurrentUser;
import com.workWizard.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final CurrentUser currentUser;

    public AuthController(AuthService auth, CurrentUser currentUser) {
        this.auth = auth;
        this.currentUser = currentUser;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        return new TokenResponse(auth.login(req));
    }

    @PostMapping("/refresh")
    public TokenResponse refresh() {
        return new TokenResponse(auth.refresh(currentUser.get().getUsername()));
    }
}
