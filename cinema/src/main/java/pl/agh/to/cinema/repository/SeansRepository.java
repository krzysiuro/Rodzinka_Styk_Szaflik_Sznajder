package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.Seans;

public interface SeansRepository extends JpaRepository<Seans, Long> {
}
