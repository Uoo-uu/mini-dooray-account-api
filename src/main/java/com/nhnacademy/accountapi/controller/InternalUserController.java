package com.nhnacademy.accountapi.controller;

import com.nhnacademy.accountapi.dto.request.LoginRequest;
import com.nhnacademy.accountapi.dto.response.LoginResponse;
import com.nhnacademy.accountapi.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/internal/api/auth")
public class InternalUserController {

    private final AuthService authService;

    // POST /internal/api/auth/login
    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
