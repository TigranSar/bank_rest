package com.example.bankcards.controller;

import com.example.bankcards.dto.auth.AuthResponse;
import com.example.bankcards.dto.auth.LoginDto;
import com.example.bankcards.dto.auth.RegisterDto;
import com.example.bankcards.service.auth.LoginService;
import com.example.bankcards.service.auth.RegisterUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/auth"})
@RequiredArgsConstructor
public class AuthController {
    private final LoginService loginService;
    private final RegisterUserService registerUserService;

    @PostMapping({"/login"})
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginDto login) {
        return ResponseEntity.ok(loginService.login(login));
    }

    @PostMapping({"/register"})
    public ResponseEntity<AuthResponse> register(@RequestBody @Valid RegisterDto register) {
        return ResponseEntity.ok(registerUserService.createUser(register));
    }
}
