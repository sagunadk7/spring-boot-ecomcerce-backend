package com.sagun.ecommerce_backend.service;

import com.sagun.ecommerce_backend.customExceptions.UserNotFoundException;
import com.sagun.ecommerce_backend.dto.UserProfileUpdateRequestDTO;
import com.sagun.ecommerce_backend.dto.UserProfileUpdateResponseDTO;
import com.sagun.ecommerce_backend.entity.User;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;



    @Transactional
    public UserProfileUpdateResponseDTO patchProfile(UserPrincipal principal, UserProfileUpdateRequestDTO requestDTO){

        String phoneNumber = principal.getPhoneNumber();
        User user = repository.findByPhoneNumber(phoneNumber).orElseThrow(() -> new UserNotFoundException("User does not exists"));
        if(!user.isEnabled()){
            throw new DisabledException("User account is disabled");
        }
        if(StringUtils.hasText(requestDTO.phoneNumber()) && !requestDTO.phoneNumber().equals(user.getPhoneNumber())){
            if(repository.existsByPhoneNumber(requestDTO.phoneNumber())){
                throw new IllegalArgumentException("Phone number is already in use");
            }
            user.setPhoneNumber(requestDTO.phoneNumber());
        }
        if(StringUtils.hasText(requestDTO.email()) && !requestDTO.email().equals(user.getEmail())){
            if(repository.existsByEmail(requestDTO.email())){
                throw new IllegalArgumentException("Email is already in user");
            }
            user.setEmail(requestDTO.email());
        }
        if(StringUtils.hasText(requestDTO.username()) && !requestDTO.username().equals(user.getUsername())){
            if(repository.existsByUsername(requestDTO.username())){
                throw new IllegalArgumentException("Username is already in use");
            }
            user.setUsername(requestDTO.username());
        }
        User save = repository.save(user);
        return UserProfileUpdateResponseDTO.from(save);

    }



}
