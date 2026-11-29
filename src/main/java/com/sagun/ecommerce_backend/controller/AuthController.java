package com.sagun.ecommerce_backend.controller;

import com.sagun.ecommerce_backend.dto.LoginCodeResponseDTO;
import com.sagun.ecommerce_backend.dto.VerifyOtpRequestDto;
import com.sagun.ecommerce_backend.dto.VerifyOtpResponseDTO;
import com.sagun.ecommerce_backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService service;

    @PostMapping("/get-code")
    public LoginCodeResponseDTO getCode(@Valid @RequestBody String phoneNumber){
        return service.getLoginOTP(phoneNumber);
    }

    @PostMapping("/verify-otp")
    public VerifyOtpResponseDTO verifyOtp(@Valid @RequestBody VerifyOtpRequestDto requestDto){
        return service.verifyToken(requestDto);
    }



}
