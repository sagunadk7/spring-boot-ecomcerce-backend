package com.sagun.ecommerce_backend.service;

import com.sagun.ecommerce_backend.customExceptions.ProductDoesNotExist;
import com.sagun.ecommerce_backend.customExceptions.UserNotFoundException;
import com.sagun.ecommerce_backend.dto.AddProductRequestDTO;
import com.sagun.ecommerce_backend.dto.ProductResponseDTO;
import com.sagun.ecommerce_backend.dto.UpdateProductRequestDTO;
import com.sagun.ecommerce_backend.entity.Product;
import com.sagun.ecommerce_backend.entity.User;
import com.sagun.ecommerce_backend.enums.ProductCategory;
import com.sagun.ecommerce_backend.principal.UserPrincipal;
import com.sagun.ecommerce_backend.repository.ProductRepository;
import com.sagun.ecommerce_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductResponseDTO addProduct(UserPrincipal principal, AddProductRequestDTO request){
        User user = userRepository.findById(principal.getUserId()).orElseThrow(() -> new UserNotFoundException("User does not exists"));
        Product product = new Product();
        product.setName(request.productName());
        product.setDescription(request.description()!=null?request.description():"Product details unavailable");
        product.setCategories(request.categories());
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

    public ProductResponseDTO updateProductById(Long productId, UpdateProductRequestDTO request, UserPrincipal principal){
        Long userId = principal.getUserId();
        Product product = productRepository.findById(productId).orElseThrow(() -> new ProductDoesNotExist("Product does not exists"));
        Long productOwner = product.getUser().getId();
        if(!productOwner.equals(userId)){
            throw new AccessDeniedException("You are not allowed to update this product");
        }
        if(StringUtils.hasText(request.productName()) && !Objects.equals(product.getName(), request.productName())){
            String name = request.productName().trim();
            product.setName(name);
        }
        if(StringUtils.hasText(request.description()) && !Objects.equals(product.getDescription(), request.description())){
            String description = request.description().trim();
            product.setDescription(description);
        }

        if(request.categories() != null && !request.categories().isEmpty()){
            for(ProductCategory category: request.categories()){
                if(!product.getCategories().contains(category)){
                    product.getCategories().add(category);
                }
            }
        }

        if(request.price() != null && request.price().compareTo(BigDecimal.ZERO) > 0 && !Objects.equals(product.getPrice(), request.price())){
            product.setPrice(request.price());
        }
        if(StringUtils.hasText(request.currency()) && !Objects.equals(product.getCurrency(), request.currency())){
            product.setCurrency(request.currency());
        }
        if(request.stockQuantity() != null && !Objects.equals(product.getStockQuantity(), request.stockQuantity())){
            product.setStockQuantity(request.stockQuantity());
        }
        Product save = productRepository.save(product);
        return ProductResponseDTO.from(save);
    }

    public void deleteById(UserPrincipal principal, Long productId){
        Long userId = principal.getUserId();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductDoesNotExist("Product does not exists"));
        if(!Objects.equals(userId, product.getUser().getId())){
            throw new AccessDeniedException("You do not have permission to delete this product");
        }
        productRepository.delete(product);
    }

    public List<ProductResponseDTO> getMyProducts(UserPrincipal principal){
        Long userId = principal.getUserId();
        if(userId == null || userId <= 0 ){
            throw new AccessDeniedException("Invalid request");
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User does not exists"));
        List<Product> products = user.getProducts();
        return products.stream().map(ProductResponseDTO::from).toList();

    }

}
