package pl.agh.to.cinema.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pl.agh.to.cinema.model.Room;
import pl.agh.to.cinema.repository.RoomRepository;

import java.util.List;

@Component
public class RoomInitializer implements CommandLineRunner {

    private final RoomRepository roomRepository;

    public RoomInitializer(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    public void run(String... args) {
        if (roomRepository.count() > 0) {
            return;
        }

        roomRepository.saveAll(List.of(
                createRoom("Sala 1", 10, 12, "2D"),
                createRoom("Sala 2", 8, 10, "3D"),
                createRoom("Sala 3 IMAX", 12, 16, "IMAX"),
                createRoom("Sala VIP", 5, 8, "VIP")
        ));
    }

    private Room createRoom(String name, int rows, int seatsInRow, String type) {
        Room room = new Room();
        room.setName(name);
        room.setNumberOfRows(rows);
        room.setNumbersInARow(seatsInRow);
        room.setTypeOfRoom(type);
        return room;
    }
}
