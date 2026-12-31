package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.agh.to.cinema.model.Room;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Query("""
            SELECT r FROM Room r
            WHERE (:type IS NULL OR LOWER(r.typeOfRoom) = LOWER(:type))
              AND (:minCapacity IS NULL OR (r.numberOfRows * r.numbersInARow) >= :minCapacity)
              AND (:maxCapacity IS NULL OR (r.numberOfRows * r.numbersInARow) <= :maxCapacity)
            """)
    List<Room> findFiltered(
            @Param("type") String type,
            @Param("minCapacity") Integer minCapacity,
            @Param("maxCapacity") Integer maxCapacity
    );
}