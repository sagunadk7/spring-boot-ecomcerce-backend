package com.sagun.ecommerce_backend.controller;

import com.sagun.ecommerce_backend.dto.AddProductRequestDTO;
import com.sagun.ecommerce_backend.dto.ProductResponseDTO;
import com.sagun.ecommerce_backend.dto.UpdateProductRequestDTO;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    @PostMapping
    public ResponseEntity<ProductResponseDTO> addProduct(@Valid @RequestBody AddProductRequestDTO requestDTO,
                                                         @AuthenticationPrincipal UserPrincipal principal){
        return ResponseEntity.ok(service.addProduct(principal, requestDTO));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponseDTO> getProduct(@PathVariable Long productId){
        return ResponseEntity.ok(service.getProductById(productId));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ProductResponseDTO> updateProductById(@PathVariable Long productId,
                                                                @AuthenticationPrincipal UserPrincipal principal,
                                                                @Valid @RequestBody UpdateProductRequestDTO requestDTO){
        return ResponseEntity.ok(service.updateProductById(productId, requestDTO, principal));
    }
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProductById(@PathVariable Long productId,
                                  @AuthenticationPrincipal UserPrincipal principal){
        service.deleteById(principal, productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<ProductResponseDTO> getMyProducts(@AuthenticationPrincipal UserPrincipal principal){
        return service.getMyProducts(principal);
    }

}
