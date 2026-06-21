package com.ms.user.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record VerifyCodeDto(
        @NotBlank @Email String email,
        @NotBlank String codigo
) {}
