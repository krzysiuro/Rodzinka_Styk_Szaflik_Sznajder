package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.HistoriaRezerwacji;

public interface HistoriaRezerwacjiRepository extends JpaRepository<HistoriaRezerwacji, Long> {
}
