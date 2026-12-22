package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.Seance;

@Repository
public interface SeanseRepository extends JpaRepository<Seance, Long> {
    boolean existsByRoomIdAndStartDateAfter(Long roomId, java.time.LocalDateTime now);
}
