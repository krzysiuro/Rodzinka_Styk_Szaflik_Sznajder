package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.Seance;

public interface SeanseRepository extends JpaRepository<Seance, Long> {
}
