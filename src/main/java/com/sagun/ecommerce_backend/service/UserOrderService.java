package com.sagun.ecommerce_backend.service;

import com.sagun.ecommerce_backend.dto.OrderResponseDTO;
import com.sagun.ecommerce_backend.entity.Order;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserOrderService {

    private final OrderRepository orderRepository;

    public List<OrderResponseDTO> getUserOrder(UserPrincipal principal){
        Long userId = principal.getUserId();
        List<Order> orderNotFound = orderRepository.findByUserId(userId).orElseThrow(() -> new EntityNotFoundException("Order not found"));
        List<OrderResponseDTO> responseDTOS = new ArrayList<>();
        for(Order order: orderNotFound){
            responseDTOS.add(OrderResponseDTO.from(order));
        }
        return responseDTOS;
    }


}
