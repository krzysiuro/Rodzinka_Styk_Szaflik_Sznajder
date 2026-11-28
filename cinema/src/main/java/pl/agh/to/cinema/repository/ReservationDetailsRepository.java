package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.ReservationDetails;

public interface SzczegolyRezerwacjiRepository extends JpaRepository<ReservationDetails, Long> {
}
