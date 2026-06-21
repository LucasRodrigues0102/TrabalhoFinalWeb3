package com.ms.user.controllers;

import com.ms.user.dtos.LoginResponseDto;
import com.ms.user.dtos.RequestCodeDto;
import com.ms.user.dtos.VerifyCodeDto;
import com.ms.user.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/request-code")
    public ResponseEntity<Void> requestCode(@RequestBody @Valid RequestCodeDto dto) {
        authService.requestCode(dto.email());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verify-code")
    public ResponseEntity<LoginResponseDto> verifyCode(@RequestBody @Valid VerifyCodeDto dto) {
        LoginResponseDto response = authService.verifyCode(dto.email(), dto.codigo());
        return ResponseEntity.ok(response);
    }
}
