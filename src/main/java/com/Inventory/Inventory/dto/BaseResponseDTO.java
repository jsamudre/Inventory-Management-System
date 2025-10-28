package com.Inventory.Inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class BaseResponseDTO<T> {
    private String status;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    public static <T> BaseResponseDTO<T> success(String message, T data) {
        return new BaseResponseDTO<>("SUCCESS", message, data, LocalDateTime.now());
    }

    public static <T> BaseResponseDTO<T> error(String message) {
        return new BaseResponseDTO<>("ERROR", message, null, LocalDateTime.now());
    }
}