package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.Film;

public interface FilmRepository extends JpaRepository<Film, Long> {
}