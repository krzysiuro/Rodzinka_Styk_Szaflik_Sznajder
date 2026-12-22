package pl.agh.to.cinema.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn
) {
}