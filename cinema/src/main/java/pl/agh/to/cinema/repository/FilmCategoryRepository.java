package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.FilmCategory;

@Repository
public interface FilmCategoryRepository extends JpaRepository<FilmCategory, Long> {
}
