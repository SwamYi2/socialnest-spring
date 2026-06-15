package com.github.swamyi.socialnest.dto;

import java.time.LocalDateTime;

public record PostDTO(
    Long id,
    String content,
    UserDTO user,
    int likeCount,
    int dislikeCount,
    int commentCount,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    boolean likedByMe,
    boolean dislikedByMe
) {}
