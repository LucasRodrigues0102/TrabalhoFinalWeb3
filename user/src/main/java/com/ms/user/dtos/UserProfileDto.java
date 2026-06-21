package com.ms.user.dtos;

import com.ms.user.models.UserModel;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record UserProfileDto(
        UUID userId,
        String name,
        String email,
        Set<String> roles
) {
    public static UserProfileDto fromUser(UserModel user) {
        return new UserProfileDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRoles().stream()
                        .map(r -> r.getRoleName().name())
                        .collect(Collectors.toSet())
        );
    }
}
