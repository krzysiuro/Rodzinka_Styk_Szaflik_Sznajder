package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.Film;

import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FilmRepository extends JpaRepository<Film, Long> {
    boolean existsByFilmCategories_Id(Long categoryId);

    @Query("""
        SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
        FROM Seance s
        WHERE s.film.id = :filmId
        """)
    boolean hasAssignedSeances(@Param("filmId") Long filmId);

    @Query("""
        SELECT f FROM Film f
        WHERE (:title IS NULL
               OR LOCATE(LOWER(:title), LOWER(f.title)) > 0)
          AND (:director IS NULL
               OR LOCATE(LOWER(:director), LOWER(f.director)) > 0)
          AND (:categoryId IS NULL OR EXISTS (
                SELECT c.id FROM Film matchedFilm
                JOIN matchedFilm.filmCategories c
                WHERE matchedFilm.id = f.id
                  AND c.id = :categoryId
          ))
          AND (:minAverageGrade IS NULL
               OR f.averageGrade >= :minAverageGrade)
          AND (:minDuration IS NULL
               OR f.timeOfPlanMin >= :minDuration)
          AND (:maxDuration IS NULL
               OR f.timeOfPlanMin <= :maxDuration)
          AND (:premiereFrom IS NULL
               OR f.premierData >= :premiereFrom)
          AND (:premiereTo IS NULL
               OR f.premierData <= :premiereTo)
        """)
    List<Film> findFiltered(
            @Param("title") String title,
            @Param("director") String director,
            @Param("categoryId") Long categoryId,
            @Param("minAverageGrade") BigDecimal minAverageGrade,
            @Param("minDuration") Integer minDuration,
            @Param("maxDuration") Integer maxDuration,
            @Param("premiereFrom") LocalDate premiereFrom,
            @Param("premiereTo") LocalDate premiereTo,
            Pageable pageable
    );
}