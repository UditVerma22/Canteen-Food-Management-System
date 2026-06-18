package com.example.canteen_backend.dto;

import com.example.canteen_backend.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private boolean success;
    private String message;
    private AuthData data;
    
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AuthData {
        private Integer id;
        private String name;
        private String email;
        private Role role;
        private String token;
    }
}
