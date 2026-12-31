package pl.agh.to.cinema.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.Set;

public record FilmRequest(

        @NotBlank(message = "Film title is required")
        @Size(max = 255)
        String title,

        String description,

        @Size(max = 255)
        String director,

        LocalDate premiereDate,

        @NotNull(message = "Film duration is required")
        @Positive(message = "Film duration must be positive")
        Integer durationMinutes,

        @NotEmpty(message = "At least one category is required")
        Set<@NotNull @Positive Long> categoryIds

) {}