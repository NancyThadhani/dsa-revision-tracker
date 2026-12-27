package com.nancy.tracker.auth;

import com.nancy.tracker.user.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {

    private final UserRepository users;

    MeController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/api/auth/me")
    AuthController.UserResponse me(Authentication authentication) {
        return users.findByEmail(authentication.getName())
            .map(user -> new AuthController.UserResponse(user.getId(), user.getEmail()))
            .orElseThrow();
    }
}
