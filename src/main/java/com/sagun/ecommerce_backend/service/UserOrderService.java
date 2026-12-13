package com.sagun.ecommerce_backend.service;

import com.sagun.ecommerce_backend.customExceptions.UserNotFoundException;
import com.sagun.ecommerce_backend.dto.OrderResponseDTO;
import com.sagun.ecommerce_backend.entity.*;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.CartRepository;
import com.sagun.ecommerce_backend.repository.OrderRepository;
import com.sagun.ecommerce_backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UserOrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;

    public List<OrderResponseDTO> getMyOrders (UserPrincipal principal){
        Long userId = principal.getUserId();
        List<Order> orderNotFound = orderRepository.findByUserId(userId).orElseThrow(() -> new EntityNotFoundException("Order not found"));
        List<OrderResponseDTO> responseDTOS = new ArrayList<>();
        for(Order order: orderNotFound){
            responseDTOS.add(OrderResponseDTO.from(order));
        }
        return responseDTOS;
    }

    public OrderResponseDTO orderAllFromCart(UserPrincipal principal){
        Long userId = principal.getUserId();
        User user  = userRepository.findById(userId).orElseThrow(()-> new UserNotFoundException("User does not exists"));
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow( () ->
                        new EntityNotFoundException("Cart does not exist.")
                );

        if(cart.getItems() == null || cart.getItems().isEmpty()){
            throw new IllegalStateException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setNumber(UUID.randomUUID().toString());
        order.setTotalAmount(BigDecimal.ZERO);


        List<CartItem> items = new ArrayList<>(cart.getItems());
        BigDecimal totalAmount = BigDecimal.ZERO;
        for(CartItem cartItem: items){
            Product product = cartItem.getProduct();
            if(product == null){
                continue;
            }
            BigDecimal unitPrice = product.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(
                    BigDecimal.valueOf(cartItem.getQuantity())
            );
            totalAmount = totalAmount.add(lineTotal);
            OrderItem orderItem = new OrderItem();
            orderItem.setVendor(product.getUser());
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setCurrency(product.getCurrency());
            order.addItem(orderItem);
        }
        if(order.getItems().isEmpty()){
            throw new IllegalStateException("No valid cart items");
        }
        Order savedOrder = orderRepository.save(order);
        cart.getItems().clear();
        cartRepository.save(cart);
        return OrderResponseDTO.from(savedOrder);
    }

    public OrderResponseDTO getMyOrderById(UserPrincipal principal, Long orderId){
        Long userId = principal.getUserId();
        if(userId == null || userId <= 0 ){
            throw new AccessDeniedException("Invalid Access");
        }
        Order order = orderRepository.findByUserIdAndId(userId, orderId);
        return OrderResponseDTO.from(order);
    }


}
