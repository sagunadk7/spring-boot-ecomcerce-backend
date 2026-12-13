package com.sagun.ecommerce_backend.controller;

import com.sagun.ecommerce_backend.dto.CartRequestDTO;
import com.sagun.ecommerce_backend.dto.CartResponseDTO;
import com.sagun.ecommerce_backend.dto.OrderResponseDTO;
import com.sagun.ecommerce_backend.dto.RemoveCartItemResponseDTO;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    public CartResponseDTO addToCart(@AuthenticationPrincipal UserPrincipal principal,
                                     @Valid  @RequestBody List<CartRequestDTO> requests){
        return cartService.addItemToCart(principal, requests);
    }

    @GetMapping
    public CartResponseDTO getCartItems(@AuthenticationPrincipal UserPrincipal principal){
        return cartService.getCartItems(principal);
    }

    @GetMapping("/items/{itemId}")
    public CartResponseDTO getCartItemById(@AuthenticationPrincipal UserPrincipal principal,
                                           @PathVariable Long itemId){
        return cartService.getCartItemById(principal, itemId);
    }

    @DeleteMapping("/items/{cartItemId}")
    public RemoveCartItemResponseDTO deleteItemFromCartById(@AuthenticationPrincipal UserPrincipal principal,
                                                            @PathVariable Long cartItemId){
        return cartService.deleteCartItemsById(principal, cartItemId);
    }

}
