package com.sagun.ecommerce_backend.service;

import com.sagun.ecommerce_backend.dto.UserProfileUpdateRequestDTO;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    public void getProfileUpdateOTP(){}

    public void UpdateProfile(UserPrincipal principal, UserProfileUpdateRequestDTO requestDTO){

    }



}
