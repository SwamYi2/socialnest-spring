package com.github.swamyi.socialnest.dto;

import java.util.List;

public record PaginatedPostResponse(
    List<PostDTO> posts,
    String nextCursor
) {}
