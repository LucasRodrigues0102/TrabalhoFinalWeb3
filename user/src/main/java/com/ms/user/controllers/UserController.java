package com.ms.user.controllers;

import com.ms.user.dtos.LoginRequestDto;
import com.ms.user.dtos.LoginResponseDto;
import com.ms.user.dtos.UpdateProfileDto;
import com.ms.user.dtos.UserProfileDto;
import com.ms.user.dtos.UserRecordDto;
import com.ms.user.models.UserModel;
import com.ms.user.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserModel> saveUser(@RequestBody @Valid UserRecordDto userRecordDto) {
        UserModel saved = userService.save(userRecordDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody @Valid LoginRequestDto loginRequestDto) {
        LoginResponseDto response = userService.login(loginRequestDto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update-profile")
    public ResponseEntity<UserProfileDto> updateProfile(Authentication authentication,
                                                        @RequestBody @Valid UpdateProfileDto dto) {
        String email = authentication.getName();
        UserModel updated = userService.updateProfile(email, dto);
        return ResponseEntity.ok(UserProfileDto.fromUser(updated));
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> me(Authentication authentication) {
        String email = authentication.getName();
        UserModel user = userService.findByEmail(email);
        return ResponseEntity.ok(UserProfileDto.fromUser(user));
    }

    @GetMapping("/test/customer")
    public ResponseEntity<String> testCustomer() {
        return ResponseEntity.ok("Acesso liberado - CUSTOMER");
    }

    @GetMapping("/test/admin")
    public ResponseEntity<String> testAdmin() {
        return ResponseEntity.ok("Acesso liberado - ADMIN");
    }
}
