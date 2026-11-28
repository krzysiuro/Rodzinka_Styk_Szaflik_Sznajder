package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.FilmGrade;

public interface FilmGradeRepository extends JpaRepository<FilmGrade, Long> {
}