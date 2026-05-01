package com.example.TestProject.dto.category;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        String slug
) {
}
