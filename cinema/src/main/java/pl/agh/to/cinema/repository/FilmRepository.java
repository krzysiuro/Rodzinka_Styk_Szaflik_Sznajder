package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.Film;

@Repository
public interface FilmRepository extends JpaRepository<Film, Long> {

    boolean existsById(Long id);
}