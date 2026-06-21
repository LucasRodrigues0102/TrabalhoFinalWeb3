package com.ms.user.dtos;

import com.ms.user.models.RoleName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateProfileDto(
        @NotBlank String name,
        @NotNull RoleName role
) {}
