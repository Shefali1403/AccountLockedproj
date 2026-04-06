package com.example.lockproject.service;

import com.example.lockproject.dto.LoginRequest;
import com.example.lockproject.dto.SignupRequest;
import com.example.lockproject.entity.User;
import com.example.lockproject.repository.UserRepository;
import com.example.lockproject.security.jwtutil;
import com.example.lockproject.exception.*;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final jwtutil jwtutil;
    private final userservice userservice;

    public AuthService(UserRepository repository,
                       PasswordEncoder encoder,
                       jwtutil jwtutil,
                       userservice userservice) {
        this.repository = repository;
        this.encoder = encoder;
        this.jwtutil = jwtutil;
        this.userservice = userservice;
    }

    public String signup(SignupRequest req) {
        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        repository.save(user);
        return "User registered";
    }

    public String login(LoginRequest req) {

        User user = repository.findByUsername(req.getUsername())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // 🔒 Check lock
        if (!user.isAccountNonLocked()) {
            if (!userservice.unlockIfExpired(user)) {
                throw new AccountLockedException("Account locked. Try again later.");
            }
        }

        // ❌ Wrong password
        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            userservice.increasedAttempts(user);
            throw new InvalidCredentialsException("Invalid credentials");
        }

        // ✅ Success
        userservice.resetAttempts(user);

        return jwtutil.generateToken(user.getUsername());
    }
}