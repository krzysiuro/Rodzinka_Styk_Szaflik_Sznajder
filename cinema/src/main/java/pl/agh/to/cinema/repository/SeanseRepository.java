package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.Seance;

import java.time.LocalDateTime;

@Repository
public interface SeanseRepository extends JpaRepository<Seance, Long> {
    long countByStartDateAfter(LocalDateTime now);
    boolean existsByRoomId(Long roomId);
}
