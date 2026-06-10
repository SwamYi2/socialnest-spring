package com.github.swamyi.socialnest.dto;

import java.time.LocalDateTime;

public record PostDTO(
    Long id,
    String content,
    UserDTO user,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
