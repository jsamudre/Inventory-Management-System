package com.Inventory.Inventory.controller;

import com.Inventory.Inventory.dto.BaseResponseDTO;
import com.Inventory.Inventory.dto.ProductDTO;
import com.Inventory.Inventory.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<BaseResponseDTO<ProductDTO>> addProduct(@RequestBody ProductDTO productDTO) {
        if (productDTO == null)
            return ResponseEntity.badRequest().body(BaseResponseDTO.error("Product data is missing"));
        ProductDTO saved = productService.addProduct(productDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponseDTO.success("Product added successfully", saved));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DEALER','CUSTOMER')")
    public ResponseEntity<BaseResponseDTO<ProductDTO>> getProductById(@PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(BaseResponseDTO.success("Product fetched successfully", product));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DEALER','CUSTOMER')")
    public ResponseEntity<BaseResponseDTO<Page<ProductDTO>>> getAllProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProductDTO> products = productService.getAllProducts(category, brand, minPrice, maxPrice, page, size);
        return ResponseEntity.ok(BaseResponseDTO.success("Products fetched successfully", products));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponseDTO<ProductDTO>> updateProduct(@PathVariable Long id, @RequestBody ProductDTO dto) {
        ProductDTO updated = productService.updateProduct(id, dto);
        return ResponseEntity.ok(BaseResponseDTO.success("Product updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponseDTO<String>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(BaseResponseDTO.success("Product deleted (ID: " + id + ")", null));
    }

    @PutMapping("/{id}/stock")
    @PreAuthorize("hasRole('DEALER')")
    public ResponseEntity<BaseResponseDTO<String>> updateStock(@PathVariable Long id,
                                                               @RequestParam int change,
                                                               @RequestParam Long userId) {
        productService.updateStock(id, change, userId);
        return ResponseEntity.ok(BaseResponseDTO.success("Stock updated for product ID: " + id, null));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN','DEALER')")
    public ResponseEntity<BaseResponseDTO<List<ProductDTO>>> getLowStockProducts() {
        List<ProductDTO> lowStock = productService.getLowStockProducts();
        return ResponseEntity.ok(BaseResponseDTO.success("Low-stock products fetched", lowStock));
    }
}