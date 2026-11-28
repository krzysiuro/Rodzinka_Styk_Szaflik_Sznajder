package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.ReservationHistory;

public interface HistoriaRezerwacjiRepository extends JpaRepository<ReservationHistory, Long> {
}
