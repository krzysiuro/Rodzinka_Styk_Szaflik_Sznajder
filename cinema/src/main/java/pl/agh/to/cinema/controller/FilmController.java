package pl.agh.to.cinema.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.agh.to.cinema.model.Film;
import pl.agh.to.cinema.repository.FilmRepository;

@RestController
@RequestMapping("/film")
public class FilmController {

    private final FilmRepository filmRepository;

    public FilmController(FilmRepository filmRepository){
        this.filmRepository = filmRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Film addFilm(@RequestBody Film film){
        return filmRepository.save(film);
    }
}
