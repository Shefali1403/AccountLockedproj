package com.example.lockproject.controller;

import com.example.lockproject.dto.LoginRequest;
import com.example.lockproject.dto.SignupRequest;
import com.example.lockproject.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service){
        this.service=service;
    }
    @PostMapping("/signup")
    public String signup(@RequestBody SignupRequest req){
        return service.signup(req);
    }
    @PostMapping("/login")
    public String login(@RequestBody LoginRequest req){
        return service.login(req);
    }
}
