package com.sagun.ecommerce_backend.service;

import com.sagun.ecommerce_backend.dto.VendorOrderResponseDTO;
import com.sagun.ecommerce_backend.entity.OrderItem;
import com.sagun.ecommerce_backend.enums.OrderItemStatus;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.OrderItemRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class VendorOrderService {

    private final OrderItemRepository orderItemRepository;

    public Page<VendorOrderResponseDTO> getMyOrderItem(UserPrincipal principal, Pageable pageable){
        return orderItemRepository.findByVendorId(principal.getUserId(), pageable)
                .map(VendorOrderResponseDTO::from);
    }

    public VendorOrderResponseDTO updateStatus(UserPrincipal principal, Long orderItemId, OrderItemStatus newStatus){
        OrderItem item = orderItemRepository.findByIdAndVendorId(orderItemId, principal.getUserId())
                .orElseThrow(()->
                        new EntityNotFoundException(
                                "Order item does not exists"
                        ));
        if(item.getStatus() == OrderItemStatus.DELIVERED || item.getStatus() == OrderItemStatus.CANCELLED){
            throw new IllegalStateException("Order item is already "+item.getStatus());
        }

        item.setStatus(newStatus);
        return VendorOrderResponseDTO.from(item);
    }


}
