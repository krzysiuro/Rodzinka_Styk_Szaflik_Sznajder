package pl.agh.to.cinema.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RoomRequest(
        @NotBlank(message = "Room name is required")
        String name,

        @NotNull(message = "Number of rows is required")
        @Positive(message = "Number of rows must be positive")
        Integer numberOfRows,

        @NotNull(message = "Number of seats in a row is required")
        @Positive(message = "Number of seats in a row must be positive")
        Integer numbersInARow,

        @NotBlank(message = "Room type is required")
        String typeOfRoom
) {}
