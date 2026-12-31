package pl.agh.to.cinema.dto;

import pl.agh.to.cinema.model.Film;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FilmResponse(
        Long id,
        String title,
        String description,
        String director,
        LocalDate premiereDate,
        Integer durationMinutes,
        BigDecimal averageGrade,
        List<FilmCategoryResponse> categories
) {
    public static FilmResponse from(Film film) {
        return new FilmResponse(
                film.getId(),
                film.getTitle(),
                film.getDescription(),
                film.getDirector(),
                film.getPremierData(),
                film.getTimeOfPlanMin(),
                film.getAverageGrade(),
                film.getFilmCategories()
                        .stream()
                        .map(FilmCategoryResponse::from)
                        .toList()
        );
    }
}