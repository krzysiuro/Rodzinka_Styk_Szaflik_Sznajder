package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.ReservationHistory;

public interface ReservationHistoryRepository extends JpaRepository<ReservationHistory, Long> {
}
