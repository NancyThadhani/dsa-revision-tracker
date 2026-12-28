package com.nancy.tracker.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, LoginLimiter limiter) throws Exception {
        http
            .csrf(csrf -> csrf.spa().ignoringRequestMatchers("/api/auth/signup", "/api/auth/login"))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/hello", "/", "/index.html", "/assets/**", "/favicon.svg",
                    "/icons.svg", "/api/auth/signup", "/error").permitAll()
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginProcessingUrl("/api/auth/login")
                .usernameParameter("email")
                .successHandler((request, response, authentication) -> {
                    limiter.succeeded(authentication.getName());
                    response.setStatus(204);
                })
                .failureHandler((request, response, exception) -> {
                    if (exception instanceof LockedException) {
                        response.setStatus(429);
                        return;
                    }
                    if (exception instanceof BadCredentialsException) {
                        limiter.failed(request.getParameter("email"));
                    }
                    response.setStatus(401);
                }))
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((request, response, authentication) -> response.setStatus(204)))
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }
}
