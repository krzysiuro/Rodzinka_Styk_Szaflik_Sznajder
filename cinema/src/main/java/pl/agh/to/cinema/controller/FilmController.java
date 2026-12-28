package pl.agh.to.cinema.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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
    public Film addFilm(@RequestBody Film film){
        return filmRepository.save(film);
    }
}
