package com.sagun.ecommerce_backend.service;

import com.sagun.ecommerce_backend.entity.LoginCode;
import com.sagun.ecommerce_backend.entity.User;
import com.sagun.ecommerce_backend.enums.Role;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository repository;

    @Override
    public UserPrincipal loadUserByUsername( String phoneNumber) throws UsernameNotFoundException {
        User user = repository.findByPhoneNumber(phoneNumber).orElseThrow(() -> new UsernameNotFoundException("User does not exist"));
        List<Role> roles = user.getRoles();
        user.setRoles(roles);
        return UserPrincipal.from(user);
    }
}
