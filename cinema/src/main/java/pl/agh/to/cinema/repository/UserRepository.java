package pl.agh.to.cinema.repository;

import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import pl.agh.to.cinema.model.Roles;
import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByLogin(String login);
    Optional<User> findByEmail(String email);
    List<User> findByRolesIn(List<Roles> roles);
    long countByRoles(Roles role);
    boolean existsByLogin(String login);
    boolean existsByEmail(String email);
    boolean existsByRoles(Roles role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.roles = :role ORDER BY u.id")
    List<User> findByRolesForUpdate(@Param("role") Roles role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);
}
