
package com.library.user_service.dto;

public record AuthResponse(
        String token,
        String tokenType,
        String email,
        String role
) {
}
