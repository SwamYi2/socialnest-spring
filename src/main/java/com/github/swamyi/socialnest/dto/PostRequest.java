package com.github.swamyi.socialnest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PostRequest(
    @NotBlank String content,
    @NotNull Long userId
) {}
