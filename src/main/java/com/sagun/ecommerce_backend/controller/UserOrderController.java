package com.sagun.ecommerce_backend.controller;

import com.sagun.ecommerce_backend.dto.OrderResponseDTO;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.service.UserOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/user/order")
public class UserOrderController {

    private final UserOrderService orderService;

    @GetMapping
    public List<OrderResponseDTO> getMyOrders(@AuthenticationPrincipal UserPrincipal principal){
        return orderService.getMyOrders(principal);
    }

    @PostMapping
    public OrderResponseDTO orderAllItemFromCart(@AuthenticationPrincipal UserPrincipal principal){
        return orderService.orderAllFromCart(principal);
    }

    @GetMapping("/{orderId}")
    public OrderResponseDTO getMyOrderById(@AuthenticationPrincipal UserPrincipal principal,
                                                 @PathVariable Long orderId){
        return orderService.getMyOrderById(principal, orderId);
    }

}
