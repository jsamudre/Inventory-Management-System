package com.Inventory.Inventory.service;

import com.Inventory.Inventory.dto.ProductDTO;
import com.Inventory.Inventory.mapper.ProductMapper;
import com.Inventory.Inventory.model.Product;
import com.Inventory.Inventory.model.TransactionLog;
import com.Inventory.Inventory.repository.ProductRepository;
import com.Inventory.Inventory.repository.TransactionLogRepository;
import com.Inventory.Inventory.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private TransactionLogRepository transactionLogRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product product;
    private ProductDTO productDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setCategory("Electronics");
        product.setBrand("HP");
        product.setPrice(BigDecimal.valueOf(45000));
        product.setQuantity(10);
        product.setMinStockLevel(5);

        productDTO = new ProductDTO();
        productDTO.setId(1L);
        productDTO.setName("Laptop");
        productDTO.setCategory("Electronics");
        productDTO.setBrand("HP");
        productDTO.setPrice(BigDecimal.valueOf(45000));
        productDTO.setQuantity(10);
        productDTO.setMinStockLevel(5);
    }

    // Test: Add product
    @Test
    void testAddProduct() {
        when(productMapper.toEntity(productDTO)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toDTO(product)).thenReturn(productDTO);

        ProductDTO saved = productService.addProduct(productDTO);

        assertNotNull(saved);
        assertEquals("Laptop", saved.getName());
        verify(productRepository, times(1)).save(product);
    }

    // Test: Get product by ID - Success
    @Test
    void testGetProductById_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toDTO(product)).thenReturn(productDTO);

        ProductDTO result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals("Laptop", result.getName());
    }

    // Test: Get product by ID - Not Found
    @Test
    void testGetProductById_NotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> productService.getProductById(1L));
    }

    // Test: Update product
    @Test
    void testUpdateProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toDTO(product)).thenReturn(productDTO);

        ProductDTO updated = productService.updateProduct(1L, productDTO);

        assertNotNull(updated);
        verify(productRepository, times(1)).save(product);
    }

    // Test: Delete product
    @Test
    void testDeleteProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        productService.deleteProduct(1L);
        verify(productRepository, times(1)).delete(product);
    }

    @Test
    void testDeleteProduct_NotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> productService.deleteProduct(1L));
    }

    // Test: Update stock - Increase
    @Test
    void testUpdateStock_Increase() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        productService.updateStock(1L, 5, 100L);

        verify(productRepository, times(1)).save(product);
        verify(transactionLogRepository, times(1)).save(any(TransactionLog.class));
    }

    // Test: Update stock - Negative quantity error
    @Test
    void testUpdateStock_NegativeQuantityError() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        assertThrows(ResponseStatusException.class, () -> productService.updateStock(1L, -20, 100L));
    }

    // Test: Get low-stock products
    @Test
    void testGetLowStockProducts() {
        product.setQuantity(3);
        when(productRepository.findAll()).thenReturn(List.of(product));
        when(productMapper.toDTO(product)).thenReturn(productDTO);

        List<ProductDTO> result = productService.getLowStockProducts();
        assertEquals(1, result.size());
    }
}