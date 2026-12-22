package pl.agh.to.cinema.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.agh.to.cinema.dto.RoomRequest;
import pl.agh.to.cinema.dto.RoomResponse;
import pl.agh.to.cinema.model.Room;
import pl.agh.to.cinema.repository.RoomRepository;
import pl.agh.to.cinema.repository.SeanceRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final SeanceRepository seanceRepository;

    public RoomService(RoomRepository roomRepository, SeanceRepository seanceRepository) {
        this.roomRepository = roomRepository;
        this.seanceRepository = seanceRepository;
    }

    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        if (roomRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room with this name already exists");
        }

        Room room = new Room();
        room.setName(request.name().trim());
        room.setNumberOfRows(request.numberOfRows());
        room.setNumbersInARow(request.numbersInARow());
        room.setTypeOfRoom(request.typeOfRoom().trim());

        return RoomResponse.from(roomRepository.save(room));
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> getRooms(String type, Integer minCapacity, Integer maxCapacity) {
        String normalizedType = (type == null || type.isBlank()) ? null : type.trim();
        return roomRepository.findFiltered(normalizedType, minCapacity, maxCapacity)
                .stream()
                .map(RoomResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoomResponse getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
        return RoomResponse.from(room);
    }

    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));

        String newName = request.name().trim();
        if (roomRepository.existsByNameIgnoreCaseAndIdNot(newName, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room with this name already exists");
        }

        room.setName(newName);
        room.setNumberOfRows(request.numberOfRows());
        room.setNumbersInARow(request.numbersInARow());
        room.setTypeOfRoom(request.typeOfRoom().trim());

        return RoomResponse.from(roomRepository.save(room));
    }

    @Transactional
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found");
        }

        if (seanceRepository.existsByRoomIdAndStartDateAfter(id, LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete room with upcoming seances"
            );
        }

        roomRepository.deleteById(id);
    }
}
