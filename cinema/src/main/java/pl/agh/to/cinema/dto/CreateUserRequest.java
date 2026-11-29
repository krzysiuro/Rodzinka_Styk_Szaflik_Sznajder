package pl.agh.to.cinema.dto;

import jakarta.validation.constraints.*;
import pl.agh.to.cinema.model.Roles;

import java.time.LocalDate;

public record CreateUserRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @NotBlank
        @Size(max = 100)
        String surname,

        @NotBlank
        @Size(min = 3, max = 50)
        String login,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @Past
        LocalDate dateOfBirth,

        Roles role

) {
}