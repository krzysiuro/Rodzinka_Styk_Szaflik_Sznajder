package pl.agh.to.cinema.repository;

import pl.agh.to.cinema.model.Uzytkownik;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UzytkownikRepository extends JpaRepository<Uzytkownik, Long> {
    Optional<Uzytkownik> findByLogin(String login);
    Optional<Uzytkownik> findByEmail(String email);
    boolean existsByLogin(String login);
    boolean existsByEmail(String email);
}
