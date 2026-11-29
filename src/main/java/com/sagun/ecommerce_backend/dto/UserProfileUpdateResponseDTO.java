package com.sagun.ecommerce_backend.dto;

import com.sagun.ecommerce_backend.entity.User;

import java.time.Instant;

public record UserProfileUpdateResponseDTO(
    Long id,
    String email,
    String displayName,
    Instant updatedAt
){
    public static UserProfileUpdateResponseDTO from(User user){
        return new UserProfileUpdateResponseDTO(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getUpdateAt());
    }
}
