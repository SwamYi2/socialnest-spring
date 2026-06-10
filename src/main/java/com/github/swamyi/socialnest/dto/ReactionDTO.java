package com.github.swamyi.socialnest.dto;

import com.github.swamyi.socialnest.model.Reaction.ReactionType;
import java.time.LocalDateTime;

public record ReactionDTO(
    Long id,
    ReactionType type,
    Long userId,
    Long postId,
    Long commentId,
    LocalDateTime createdAt
) {}
