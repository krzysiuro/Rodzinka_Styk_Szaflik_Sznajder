package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.KategoriaFilmu;

public interface KategoriaFilmuRepository extends JpaRepository<KategoriaFilmu, Long> {
}
