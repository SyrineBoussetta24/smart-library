
package com.library.loan_service.dto;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String role
) {}
