package com.github.swamyi.socialnest.dto;

public record ReactionResponse(
    int likeCount,
    int dislikeCount,
    boolean likedByMe,
    boolean dislikedByMe
) {}
