
package com.library.user_service.dto;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String role
) {
}
