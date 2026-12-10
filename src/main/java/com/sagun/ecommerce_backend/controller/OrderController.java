package com.sagun.ecommerce_backend.controller;

import com.sagun.ecommerce_backend.dto.OrderResponseDTO;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/order")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/user")
    public List<OrderResponseDTO> getUserOrder(@AuthenticationPrincipal UserPrincipal principal){
        return orderService.getOrder(principal);
    }
    @GetMapping("/vendor")
    public List<OrderResponseDTO> getVendorOrder(@AuthenticationPrincipal UserPrincipal principal){
        return orderService.getOrder(principal);
    }

}
