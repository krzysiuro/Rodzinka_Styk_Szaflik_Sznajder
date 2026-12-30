package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.Seance;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SeanseRepository extends JpaRepository<Seance, Long> {
    long countByStartDateAfter(LocalDateTime now);

    boolean existsByRoomId(Long roomId);

    Seance findByFilm_Id(Long filmId);

    void deleteByFilm_Id(Long filmId);

    List<Seance> findByRoom_Id(Long filmId);

    @Query("""
        select s from Seance s
        where (:fromDate is null or s.startDate >= :fromDate)
        and (:todateExclusive is null or s.startDate <= :toDateExclusive)
        and (:filmId is null or s.film.id = :filmId)
        and (:roomId is null or s.room.id = :roomId)
    """)
    List<Seance> searchSeance(@Param("fromDate") LocalDateTime fromDate,
                              @Param("toDateExclusive") LocalDateTime toDateExclusive,
                              @Param("filmId") Long filmId,
                              @Param("roomId") Long roomId);
}
