package com.github.swamyi.socialnest.dto;

import com.github.swamyi.socialnest.model.Reaction.ReactionType;
import jakarta.validation.constraints.NotNull;

public record ReactionRequest(
    @NotNull ReactionType type,
    @NotNull Long userId,
    Long postId,
    Long commentId
) {}
