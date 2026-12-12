package com.sagun.ecommerce_backend.controller;

import com.sagun.ecommerce_backend.dto.VendorOrderResponseDTO;
import com.sagun.ecommerce_backend.enums.OrderItemStatus;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.service.VendorOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vendor/order-items")
@RequiredArgsConstructor
public class VendorOrderController {

    private final VendorOrderService vendorOrderService;

    @GetMapping
    public Page<VendorOrderResponseDTO> myOrderItems(@AuthenticationPrincipal UserPrincipal principal,
                                                     Pageable pageable){
        System.out.println("Hello I am here");
        return vendorOrderService.getMyOrderItem(principal,pageable);
    }

    @PatchMapping("/{id}/status")
    public VendorOrderResponseDTO updateStatus(@AuthenticationPrincipal UserPrincipal principal,
                                               @PathVariable Long id,
                                               @RequestParam OrderItemStatus status){
        return vendorOrderService.updateStatus(principal,id,status);
    }

}
