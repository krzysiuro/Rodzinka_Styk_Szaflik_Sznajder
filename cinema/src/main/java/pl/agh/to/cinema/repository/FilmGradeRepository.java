package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.FilmGrade;

@Repository
public interface FilmGradeRepository extends JpaRepository<FilmGrade, Long> {
    void deleteByFilmId(Long filmId);
}