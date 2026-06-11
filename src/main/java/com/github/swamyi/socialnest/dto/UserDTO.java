package com.github.swamyi.socialnest.dto;

import java.time.LocalDateTime;

public record UserDTO(
    Long id,
    String username,
    String email,
    String firstName,
    String lastName,
    String imageUrl,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
