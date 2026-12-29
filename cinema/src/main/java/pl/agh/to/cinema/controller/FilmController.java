package pl.agh.to.cinema.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.agh.to.cinema.model.Film;
import pl.agh.to.cinema.repository.FilmRepository;
import pl.agh.to.cinema.service.FilmService;

@RestController
@RequestMapping("/film")
public class FilmController {

    private final FilmRepository filmRepository;

    private final FilmService filmService;

    public FilmController(FilmRepository filmRepository, FilmService filmService){
        this.filmRepository = filmRepository;
        this.filmService=filmService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Film addFilm(@RequestBody Film film){
        return filmRepository.save(film);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFilm(@PathVariable Long id){
        filmService.deleteFilm(id);
    }
}
