package com.renata.traveleasy.dto;

import com.renata.traveleasy.model.Role;

public record UserResponseDTO(
        Long id,
        String email,
        String fullName,
        Role role) {
}
