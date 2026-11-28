package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.ReservationDetails;

public interface ReservationDetailsRepository extends JpaRepository<ReservationDetails, Long> {
}
