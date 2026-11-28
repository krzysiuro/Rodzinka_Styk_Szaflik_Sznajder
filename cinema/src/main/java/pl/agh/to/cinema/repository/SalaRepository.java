package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.Sala;

public interface SalaRepository extends JpaRepository<Sala, Long> {
}