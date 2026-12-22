package pl.agh.to.cinema.dto;

import jakarta.validation.constraints.NotNull;
import pl.agh.to.cinema.model.Roles;

public record ChangeRoleRequest(@NotNull Roles role) {
}