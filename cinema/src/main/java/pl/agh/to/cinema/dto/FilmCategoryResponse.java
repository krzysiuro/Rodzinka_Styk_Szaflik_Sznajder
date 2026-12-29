package pl.agh.to.cinema.dto;

import pl.agh.to.cinema.model.FilmCategory;

public record FilmCategoryResponse(
        Long id,
        String type,
        String name
) {
    public static FilmCategoryResponse from(FilmCategory category) {
        return new FilmCategoryResponse(
                category.getId(),
                category.getType(),
                category.getName()
        );
    }
}