package com.Inventory.Inventory.mapper;

import com.Inventory.Inventory.dto.ProductDTO;
import com.Inventory.Inventory.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    // Convert DTO → Entity
    public Product toEntity(ProductDTO dto) {
        if (dto == null) {
            return null;
        }

        Product product = new Product();
        product.setId(dto.getId());
        product.setName(dto.getName());
        product.setBrand(dto.getBrand());
        product.setCategory(dto.getCategory());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setMinStockLevel(dto.getMinStockLevel());
        product.setDealerId(dto.getDealerId());

        return product;
    }

    // Convert Entity → DTO
    public ProductDTO toDTO(Product product) {
        if (product == null) {
            return null;
        }

        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setBrand(product.getBrand());
        dto.setCategory(product.getCategory());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setMinStockLevel(product.getMinStockLevel());
        dto.setDealerId(product.getDealerId());

        return dto;
    }
}