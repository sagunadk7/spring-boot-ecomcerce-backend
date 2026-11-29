package com.sagun.ecommerce_backend.dto;

public record UserProfileUpdateRequestDTO(

        String username,
        String phoneNumber,
        String email

) {
}
