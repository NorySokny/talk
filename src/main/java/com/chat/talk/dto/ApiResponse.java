package com.chat.talk.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private int status;
    private boolean success;
    private String message;
    private T data;
    private Object metadata;

    // Success response with data
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, true, "Success", data, null);
    }
    
    // Success response with custom message
    public static <T> ApiResponse<T> success(int code, String message, T data) {
        return new ApiResponse<>(code, true, message, data, null);
    }

    // Success response without data
    public static <T> ApiResponse<T> success(int code, String message) {
        return new ApiResponse<>(code, true, message, null, null);
    }

    // Error response
    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, false, message, null, null);
    }
}