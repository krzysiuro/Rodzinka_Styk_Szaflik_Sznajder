package pl.agh.to.cinema.service;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.agh.to.cinema.model.Film;
import pl.agh.to.cinema.repository.FilmGradeRepository;
import pl.agh.to.cinema.repository.FilmRepository;
import pl.agh.to.cinema.repository.ReservationRepository;
import pl.agh.to.cinema.repository.SeanseRepository;

@Service
@Transactional
public class FilmService {
    private final ReservationRepository reservationRepository;
    private final FilmRepository filmRepository;
    private final SeanseRepository seanseRepository;
    private final FilmGradeRepository filmGradeRepository;

    public FilmService(
            FilmRepository filmRepository,
            ReservationRepository reservationRepository,
            SeanseRepository seanseRepository,
            FilmGradeRepository filmGradeRepository){
        this.reservationRepository=reservationRepository;
        this.filmRepository=filmRepository;
        this.seanseRepository=seanseRepository;
        this.filmGradeRepository=filmGradeRepository;
    }

    @Transactional
    public void deleteFilm(Long filmId){
        Film film = filmRepository.findById(filmId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film nie istnieje"));

        if (reservationRepository.existsBySeance_Film_Id(filmId)){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Nie można usunąć filmu, ponieważ posiada rezerwacje");
        }

        seanseRepository.deleteByFilm_Id(filmId);

        filmRepository.delete(film);

        film.getFilmCategories().clear();
        filmRepository.save(film);

        filmGradeRepository.deleteById(filmId);
    }
}
