package com.sagun.ecommerce_backend.controller;

import com.sagun.ecommerce_backend.dto.OrderResponseDTO;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.service.UserOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/order")
public class UserOrderController {

    private final UserOrderService orderService;

    @GetMapping("/user")
    public List<OrderResponseDTO> getUserOrder(@AuthenticationPrincipal UserPrincipal principal){
        return orderService.getUserOrder(principal);
    }
    @GetMapping("/vendor")
    public void getVendorOrder(@AuthenticationPrincipal UserPrincipal principal){

    }

}
