package com.Inventory.Inventory.service;

import com.Inventory.Inventory.dto.ProductDTO;
import org.springframework.data.domain.Page;
import java.util.List;

public interface ProductService {

    // Add a new product
    ProductDTO addProduct(ProductDTO productDTO);

    // Get product by ID
    ProductDTO getProductById(Long id);

    // Get all products with filters and pagination
    Page<ProductDTO> getAllProducts(
            String category,
            String brand,
            Double minPrice,
            Double maxPrice,
            int page,
            int size
    );

    // Update existing product
    ProductDTO updateProduct(Long id, ProductDTO productDTO);

    // Delete a product by ID
    void deleteProduct(Long id);

    // Update stock for a product
    void updateStock(Long productId, int change, Long userId);

    // Get all products below minimum stock level
    List<ProductDTO> getLowStockProducts();
}