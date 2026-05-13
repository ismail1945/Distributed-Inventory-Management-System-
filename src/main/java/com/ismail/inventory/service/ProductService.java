package com.ismail.inventory.service;

import com.ismail.inventory.dto.ProductRequest;
import com.ismail.inventory.entity.Product;
import com.ismail.inventory.exception.BadRequestException;
import com.ismail.inventory.exception.ResourceNotFoundException;
import com.ismail.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product create(ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("Product with SKU already exists");
        }
        Product product = new Product();
        mapRequestToProduct(request, product);
        return productRepository.save(product);
    }

    public Product update(Long id, ProductRequest request) {
        Product product = getById(id);
        if (!product.getSku().equals(request.getSku()) && productRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("Product with SKU already exists");
        }
        mapRequestToProduct(request, product);
        return productRepository.save(product);
    }

    public void delete(Long id) {
        Product product = getById(id);
        productRepository.delete(product);
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    public Page<Product> search(String query,
                                String category,
                                BigDecimal minPrice,
                                BigDecimal maxPrice,
                                int page,
                                int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.search(sanitize(query), sanitize(category), minPrice, maxPrice, pageable);
    }

    private String sanitize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private void mapRequestToProduct(ProductRequest request, Product product) {
        product.setName(request.getName().trim());
        product.setSku(request.getSku().trim());
        product.setDescription(sanitize(request.getDescription()));
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory().trim());
        product.setActive(request.getActive() == null || request.getActive());
    }
}
