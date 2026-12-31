package pl.agh.to.cinema.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FilmCategoryRequest(

        @NotBlank(message = "Category type is required")
        @Size(max = 255)
        String type,

        @NotBlank(message = "Category name is required")
        @Size(max = 255)
        String name
) {}