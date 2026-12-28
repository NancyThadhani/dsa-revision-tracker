package com.nancy.tracker.auth;

import java.util.Locale;

import com.nancy.tracker.user.UserRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserRepository users;
    private final LoginLimiter limiter;

    DatabaseUserDetailsService(UserRepository users, LoginLimiter limiter) {
        this.users = users;
        this.limiter = limiter;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return users.findByEmail(email.toLowerCase(Locale.ROOT))
            .map(user -> User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles("USER")
                .accountLocked(limiter.isBlocked(user.getEmail()))
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
