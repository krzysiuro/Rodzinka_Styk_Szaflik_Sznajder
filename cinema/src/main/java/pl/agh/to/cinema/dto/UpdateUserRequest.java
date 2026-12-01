package pl.agh.to.cinema.dto;

import jakarta.validation.constraints.*;

public record UpdateUserRequest(

        @NotBlank
        @Size(min = 3, max = 50)
        String login,

        @NotBlank
        @Size(min = 8, max = 72)
        String password

) {
}