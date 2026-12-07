package com.sagun.ecommerce_backend.service;


import com.sagun.ecommerce_backend.dto.CartRequestDTO;
import com.sagun.ecommerce_backend.dto.CartResponseDTO;
import com.sagun.ecommerce_backend.entity.Cart;
import com.sagun.ecommerce_backend.entity.CartItem;
import com.sagun.ecommerce_backend.entity.Product;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.CartRepository;
import com.sagun.ecommerce_backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    @Transactional
    public CartResponseDTO addItemToCart(UserPrincipal principal, List<CartRequestDTO> requests){
        Long userId = principal.getUserId();
        Map<Long, Integer> quantityByProductId = requests.stream()
                .collect(Collectors.toMap(
                        CartRequestDTO::productId,
                        CartRequestDTO::quantity,
                        Integer::sum
                ));
        Map<Long, Integer> request = requests.stream()
                .collect(Collectors.toMap(
                        CartRequestDTO::productId,
                        CartRequestDTO::quantity,
                        Integer::sum
                ));

        Map<Long, Product> productMap = productRepository.findAllById(quantityByProductId.keySet()).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    return newCart;
                });
        Map<Long, CartItem> existingItemsByProductId = cart.getItems().stream().collect(Collectors.toMap(item -> item.getProduct().getId(), Function.identity()));
        List<CartResponseDTO.CartIssue> issues = new ArrayList<>();
        for(Map.Entry<Long,Integer> entry: quantityByProductId.entrySet()){
            Long productId = entry.getKey();
            Integer requestQty = entry.getValue();
            Product product = productMap.get(productId);
            if(product == null){
                issues.add(new CartResponseDTO.CartIssue(productId, "Product not found", requestQty, 0));
                continue;
            }
            CartItem existingItem = existingItemsByProductId.get(productId);
            int currentCartQty = (existingItem != null) ? existingItem.getQuantity() : 0;
            int totalDesiredQty = currentCartQty + requestQty;

            if(totalDesiredQty > product.getStockQuantity()){
                issues.add(new CartResponseDTO.CartIssue(
                        productId,
                        "Insufficient stock",
                        requestQty,
                        product.getStockQuantity()
                ));
                continue;
            }
            if(existingItem != null){
                existingItem.setQuantity(totalDesiredQty);
            } else {
                CartItem newItem = new CartItem();
                newItem.setProduct(product);
                newItem.setQuantity(requestQty);
                cart.addItem(newItem);
            }
        }
        cart.setUpdateAt(Instant.now());
        List<String> currencies = cart.getItems().stream()
                .map(item -> item.getProduct().getCurrency())
                .toList();
        Cart savedCart = cartRepository.save(cart);
        return CartResponseDTO.from(savedCart, currencies, issues);
    }

    public CartResponseDTO getCartItems(UserPrincipal principal){
        Long userId = principal.getUserId();
        CartResponseDTO cartResponseDTO = new CartResponseDTO(null, null, null, null, null, null);
        Optional<Cart> cart = cartRepository.findByUserId(userId);
        if(!cart.isPresent()){
            return cartResponseDTO;
        }
        List<String> currencies = cart.get().getItems().stream()
                .map(item -> item.getProduct().getCurrency())
                .toList();
        return CartResponseDTO.from(cart.get(),currencies,null);
    }


}
