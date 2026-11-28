package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.Reservation;

public interface RezerwacjaRepository extends JpaRepository<Reservation, Long> {
}
