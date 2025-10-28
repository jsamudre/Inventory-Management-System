package com.Inventory.Inventory.service.impl;

import com.Inventory.Inventory.dto.ProductDTO;
import com.Inventory.Inventory.mapper.ProductMapper;
import com.Inventory.Inventory.model.Product;
import com.Inventory.Inventory.model.TransactionLog;
import com.Inventory.Inventory.repository.ProductRepository;
import com.Inventory.Inventory.repository.TransactionLogRepository;
import com.Inventory.Inventory.service.EmailService;
import com.Inventory.Inventory.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final TransactionLogRepository transactionLogRepository;
    private final EmailService emailService;

    @Value("${app.admin.email:admin@example.com}")
    private String adminEmail;

    // Add a new product
    @Override
    public ProductDTO addProduct(ProductDTO productDTO) {
        Product product = productMapper.toEntity(productDTO);
        Product savedProduct = productRepository.save(product);
        return productMapper.toDTO(savedProduct);
    }

    // Get product by ID
    @Override
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Product not found with ID: " + id));
        return productMapper.toDTO(product);
    }

    // Get all products with optional filters
    @Override
    public Page<ProductDTO> getAllProducts(String category, String brand, Double minPrice, Double maxPrice, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<Product> allProducts = productRepository.findAll();

        List<Product> filteredProducts = allProducts.stream()
                .filter(p -> category == null || p.getCategory().equalsIgnoreCase(category))
                .filter(p -> brand == null || p.getBrand().equalsIgnoreCase(brand))
                .filter(p -> minPrice == null || p.getPrice().compareTo(BigDecimal.valueOf(minPrice)) >= 0)
                .filter(p -> maxPrice == null || p.getPrice().compareTo(BigDecimal.valueOf(maxPrice)) <= 0)
                .collect(Collectors.toList());

        int start = Math.min((int) pageable.getOffset(), filteredProducts.size());
        int end = Math.min(start + pageable.getPageSize(), filteredProducts.size());

        List<ProductDTO> pagedProducts = filteredProducts.subList(start, end)
                .stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(pagedProducts, pageable, filteredProducts.size());
    }

    // Update existing product details
    @Override
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Product not found with ID: " + id));

        if (productDTO.getName() != null) existingProduct.setName(productDTO.getName());
        if (productDTO.getDescription() != null) existingProduct.setDescription(productDTO.getDescription());
        if (productDTO.getCategory() != null) existingProduct.setCategory(productDTO.getCategory());
        if (productDTO.getBrand() != null) existingProduct.setBrand(productDTO.getBrand());
        if (productDTO.getPrice() != null) existingProduct.setPrice(productDTO.getPrice());
        if (productDTO.getQuantity() != null) existingProduct.setQuantity(productDTO.getQuantity());

        Product updatedProduct = productRepository.save(existingProduct);
        return productMapper.toDTO(updatedProduct);
    }

    // Delete product by ID
    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Product not found with ID: " + id));
        productRepository.delete(product);
    }

    // Update stock (Dealer Only)
    @Override
    public void updateStock(Long productId, int change, Long userId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Product not found with ID: " + productId));

        int newQuantity = product.getQuantity() + change;
        if (newQuantity < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Stock cannot be negative. Current: " + product.getQuantity() + ", Change: " + change);
        }

        product.setQuantity(newQuantity);
        productRepository.save(product);

        TransactionLog log = new TransactionLog();
        log.setProductId(productId);
        log.setUserId(userId);
        log.setQuantityChanged(Math.abs(change));
        log.setChangeType(change > 0 ? "INCREASE" : "DECREASE");
        log.setCreatedAt(LocalDateTime.now());
        transactionLogRepository.save(log);

        // Send low stock alert if threshold crossed
        if (product.getMinStockLevel() != null && newQuantity < product.getMinStockLevel()) {
            sendLowStockAlertEmail(productMapper.toDTO(product));
        }

        System.out.println("Transaction logged -> Product ID: " + productId + ", Change: " + change + ", User ID: " + userId);
    }

    // Get products below minimum stock
    @Override
    public List<ProductDTO> getLowStockProducts() {
        return productRepository.findAll().stream()
                .filter(p -> p.getMinStockLevel() != null && p.getQuantity() < p.getMinStockLevel())
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }

    // Send email alert for low stock
    private void sendLowStockAlertEmail(ProductDTO productDTO) {
        String subject = "Low Stock Alert: " + productDTO.getName();
        String message = String.format("""
                Dear Admin,

                The stock level for the following product is below the minimum threshold:

                Product: %s
                Category: %s
                Price: %s
                Quantity: %d
                Minimum Stock Level: %d

                Please restock soon.

                Regards,
                Inventory Management System
                """,
                productDTO.getName(),
                productDTO.getCategory(),
                productDTO.getPrice(),
                productDTO.getQuantity(),
                productDTO.getMinStockLevel());

        emailService.sendEmail(adminEmail, subject, message);
        System.out.println("Low Stock Email sent -> " + productDTO.getName() + " to " + adminEmail);
    }
}