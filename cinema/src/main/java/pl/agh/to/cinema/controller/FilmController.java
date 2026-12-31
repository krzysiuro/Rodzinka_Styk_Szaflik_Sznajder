package pl.agh.to.cinema.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.agh.to.cinema.dto.FilmRequest;
import pl.agh.to.cinema.dto.FilmResponse;
import pl.agh.to.cinema.service.FilmService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/films")
public class FilmController {

    private final FilmService filmService;

    public FilmController(FilmService filmService) {
        this.filmService = filmService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public FilmResponse createFilm(
            @Valid @RequestBody FilmRequest request
    ) {
        return filmService.createFilm(request);
    }

    @GetMapping
    public List<FilmResponse> getFilms(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String director,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minAverageGrade,
            @RequestParam(required = false) Integer minDuration,
            @RequestParam(required = false) Integer maxDuration,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate premiereFrom,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate premiereTo,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return filmService.getFilms(
                title,
                director,
                categoryId,
                minAverageGrade,
                minDuration,
                maxDuration,
                premiereFrom,
                premiereTo,
                page,
                limit,
                sortBy,
                direction
        );
    }

    @GetMapping("/{id}")
    public FilmResponse getFilmById(@PathVariable Long id) {
        return filmService.getFilmById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public FilmResponse updateFilm(
            @PathVariable Long id,
            @Valid @RequestBody FilmRequest request
    ) {
        return filmService.updateFilm(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteFilm(@PathVariable Long id) {
        filmService.deleteFilm(id);
    }
}