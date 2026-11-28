package pl.agh.to.cinema.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.agh.to.cinema.model.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {
}