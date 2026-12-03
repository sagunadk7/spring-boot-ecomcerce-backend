package com.sagun.ecommerce_backend.service;

import com.sagun.ecommerce_backend.customExceptions.ProductDoesNotExist;
import com.sagun.ecommerce_backend.customExceptions.UserNotFoundException;
import com.sagun.ecommerce_backend.dto.AddProductRequestDTO;
import com.sagun.ecommerce_backend.dto.ProductResponseDTO;
import com.sagun.ecommerce_backend.entity.Product;
import com.sagun.ecommerce_backend.entity.User;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.ProductRepository;
import com.sagun.ecommerce_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductResponseDTO addProduct(UserPrincipal principal, AddProductRequestDTO request){
        User user = userRepository.findByPhoneNumber(principal.getPhoneNumber()).orElseThrow(() -> new UserNotFoundException("User does not exists"));
        Product product = new Product();
        product.setName(request.productName());
        product.setDescription(request.description()!=null?request.description():"Product details unavailable");
        product.setPrice(request.price());
        product.setCurrency(request.currency());
        product.setStockQuantity(request.stockQuantity());
        product.setUser(user);
        Product save = productRepository.save(product);
        return ProductResponseDTO.from(save);
    }

    public ProductResponseDTO getProductById(Long productId){
        Product product = productRepository.findById(productId).orElseThrow(() -> new ProductDoesNotExist("Product does not exists"));
        return ProductResponseDTO.from(product);
    }

}
