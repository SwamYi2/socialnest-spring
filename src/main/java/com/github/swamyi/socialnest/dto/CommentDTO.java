package com.github.swamyi.socialnest.dto;

import java.time.LocalDateTime;

public record CommentDTO(
    Long id,
    String content,
    UserDTO user,
    Long postId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
