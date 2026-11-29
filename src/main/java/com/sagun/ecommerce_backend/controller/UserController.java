package com.sagun.ecommerce_backend.controller;

import com.sagun.ecommerce_backend.repository.UserRepository;
import com.sagun.ecommerce_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user-profile")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

}
