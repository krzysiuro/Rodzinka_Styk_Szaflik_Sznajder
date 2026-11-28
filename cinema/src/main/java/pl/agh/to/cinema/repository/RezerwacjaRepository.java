package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.Rezerwacja;

public interface RezerwacjaRepository extends JpaRepository<Rezerwacja, Long> {
}
