package com.github.swamyi.socialnest.dto;

import jakarta.validation.constraints.NotBlank;

public record PostRequest(
    @NotBlank String content
) {}
