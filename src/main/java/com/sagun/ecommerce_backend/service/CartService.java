package com.sagun.ecommerce_backend.service;


import com.sagun.ecommerce_backend.dto.CartRequestDTO;
import com.sagun.ecommerce_backend.dto.CartResponseDTO;
import com.sagun.ecommerce_backend.dto.RemoveCartItemResponseDTO;
import com.sagun.ecommerce_backend.entity.Cart;
import com.sagun.ecommerce_backend.entity.CartItem;
import com.sagun.ecommerce_backend.entity.Product;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.CartRepository;
import com.sagun.ecommerce_backend.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartResponseDTO addItemToCart(UserPrincipal principal, List<CartRequestDTO> requests){
        Long userId = principal.getUserId();
        Map<Long, Integer> quantityByProductId = requests.stream()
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
                issues.add(new CartResponseDTO.CartIssue(productId, "Product does not exits", requestQty, 0));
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
        Cart cart = cartRepository.findByUserId(userId).orElse(null);
        if(cart == null){
            return CartResponseDTO.empty(List.of());
        }
        List<CartItem> items = cart.getItems();
        if( items == null || items.isEmpty()){
            return CartResponseDTO.empty(
                    cart.getId(),
                    cart.getUserId(),
                    List.of()
            );
        }

        List<String> currencies = items.stream()
                .filter(Objects::nonNull)
                .filter(item->item.getProduct() != null)
                .map(item -> item.getProduct().getCurrency())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        return CartResponseDTO.from(cart,currencies,List.of());
    }

    public RemoveCartItemResponseDTO deleteCartItemsById(UserPrincipal principal, Long cartItemId){
        if(principal == null || principal.getUserId() == null){
            throw  new IllegalArgumentException("Authenticated user information is missing");
        }
        
        if(cartItemId == null || cartItemId <= 0 ){
            throw new IllegalArgumentException(
                    "Cart item ID must be a positive number"
            );
        }
        
        Long userId = principal.getUserId();
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> 
                        new EntityNotFoundException(
                                "Cart not found for user: " + userId
                        )
                );
        List<CartItem> items = cart.getItems();
        
        if(items == null || items.isEmpty()){
            return new RemoveCartItemResponseDTO(
                    cartItemId, 
                    null, 
                    0,
                    BigDecimal.ZERO, 
                    "Your cart is already empty"
            );
        }

        CartItem itemToRemove = items.stream()
                .filter(Objects::nonNull)
                .filter(item -> Objects.equals(
                        item.getId(), cartItemId
                ))
                .findFirst()
                .orElse(null);
        
        if(itemToRemove == null ){
            return new RemoveCartItemResponseDTO(
                    cartItemId, 
                    null,
                    items.size(),
                    calculateSubTotal(items),
                    "Requested item does not exist in you cart"
            );
        }

        items.removeIf(item-> Objects.equals(item.getId(), cartItemId));
        itemToRemove.setCart(null);
        BigDecimal updatedTotal = calculateSubTotal(items);
        return new RemoveCartItemResponseDTO(
                cartItemId,
                itemToRemove.getId(),
                items.size(),
                updatedTotal,
                "Product removed from cart successfully"
        );
        
    }

    private BigDecimal calculateSubTotal(List<CartItem> items){
        
        if(items == null || items.isEmpty()){
            return BigDecimal.ZERO;
        }
        
        return items.stream()
                .filter(Objects::nonNull)
                .map(item->{
                    if (item.getProduct() == null) {
                        throw new IllegalStateException(
                                "Cart item has no associated product"
                        );
                    }
                    BigDecimal price = item.getProduct().getPrice();
                    Integer quantity = item.getQuantity();

                    if(price == null || price.signum() < 0){
                        throw new IllegalStateException(
                                "Invalid product price in cart"
                        );
                    }

                    if(quantity == null || quantity <= 0){
                        throw new IllegalStateException(
                                "Invalid cart item quantity"
                        );
                    }
                    return price.multiply(BigDecimal.valueOf(quantity));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
