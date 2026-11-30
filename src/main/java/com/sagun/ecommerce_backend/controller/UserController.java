package com.sagun.ecommerce_backend.controller;

import com.sagun.ecommerce_backend.dto.UserProfileUpdateRequestDTO;
import com.sagun.ecommerce_backend.dto.UserProfileUpdateResponseDTO;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.UserRepository;
import com.sagun.ecommerce_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user-profile")
@RequiredArgsConstructor
public class UserController {


    private final UserService service;

    @PatchMapping
    public ResponseEntity<UserProfileUpdateResponseDTO> patchProfile(@AuthenticationPrincipal UserPrincipal principal,
                                        @RequestBody UserProfileUpdateRequestDTO requestDTO){
        UserProfileUpdateResponseDTO response = service.patchProfile(principal, requestDTO);
        return ResponseEntity.ok(response);
    }

}
