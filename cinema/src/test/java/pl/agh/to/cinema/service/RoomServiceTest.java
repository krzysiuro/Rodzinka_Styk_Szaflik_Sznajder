package pl.agh.to.cinema.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.agh.to.cinema.dto.RoomRequest;
import pl.agh.to.cinema.dto.RoomResponse;
import pl.agh.to.cinema.model.Room;
import pl.agh.to.cinema.repository.RoomRepository;
import pl.agh.to.cinema.repository.SeanseRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private SeanseRepository seanceRepository;

    @InjectMocks
    private RoomService roomService;

    @Test
    void createRoom_shouldSaveAndReturnResponse() {
        RoomRequest request = new RoomRequest("Sala VIP", 5, 8, "VIP");
        when(roomRepository.existsByNameIgnoreCase("Sala VIP")).thenReturn(false);
        when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> {
            Room saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        RoomResponse response = roomService.createRoom(request);

        assertEquals(1L, response.id());
        assertEquals("Sala VIP", response.name());
        assertEquals(40, response.capacity());
        assertEquals("VIP", response.typeOfRoom());
        verify(roomRepository).save(any(Room.class));
    }

    @Test
    void createRoom_shouldThrowConflictWhenNameExists() {
        RoomRequest request = new RoomRequest("Sala 1", 10, 12, "2D");
        when(roomRepository.existsByNameIgnoreCase("Sala 1")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> roomService.createRoom(request)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(roomRepository, never()).save(any());
    }

    @Test
    void getRooms_shouldNormalizeBlankTypeToNull() {
        Room room = new Room();
        room.setId(1L);
        room.setName("Sala 1");
        room.setNumberOfRows(10);
        room.setNumbersInARow(10);
        room.setTypeOfRoom("2D");

        when(roomRepository.findFiltered(null, 50, 150)).thenReturn(List.of(room));

        List<RoomResponse> result = roomService.getRooms("   ", 50, 150);

        assertEquals(1, result.size());
        assertEquals(100, result.get(0).capacity());
        verify(roomRepository).findFiltered(null, 50, 150);
    }

    @Test
    void getRoomById_shouldThrowNotFoundWhenMissing() {
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> roomService.getRoomById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void updateRoom_shouldUpdateFieldsAndReturnResponse() {
        Room existing = new Room();
        existing.setId(1L);
        existing.setName("Sala 1");
        existing.setNumberOfRows(8);
        existing.setNumbersInARow(10);
        existing.setTypeOfRoom("2D");

        RoomRequest request = new RoomRequest("Sala 1 IMAX", 12, 15, "IMAX");

        when(roomRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(roomRepository.existsByNameIgnoreCaseAndIdNot("Sala 1 IMAX", 1L)).thenReturn(false);
        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> inv.getArgument(0));

        RoomResponse response = roomService.updateRoom(1L, request);

        assertEquals("Sala 1 IMAX", response.name());
        assertEquals(180, response.capacity());
        assertEquals("IMAX", response.typeOfRoom());
    }

    @Test
    void updateRoom_shouldThrowConflictWhenNameBelongsToAnotherRoom() {
        Room existing = new Room();
        existing.setId(1L);
        existing.setName("Sala 1");

        RoomRequest request = new RoomRequest("Sala 2", 10, 10, "3D");

        when(roomRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(roomRepository.existsByNameIgnoreCaseAndIdNot("Sala 2", 1L)).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> roomService.updateRoom(1L, request)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(roomRepository, never()).save(any());
    }

    @Test
    void deleteRoom_shouldDeleteWhenNoUpcomingSeances() {
        when(roomRepository.existsById(1L)).thenReturn(true);
        when(seanceRepository.existsByRoomIdAndStartDateAfter(eq(1L), any(LocalDateTime.class)))
                .thenReturn(false);

        assertDoesNotThrow(() -> roomService.deleteRoom(1L));
        verify(roomRepository).deleteById(1L);
    }

    @Test
    void deleteRoom_shouldThrowConflictWhenUpcomingSeancesExist() {
        when(roomRepository.existsById(1L)).thenReturn(true);
        when(seanceRepository.existsByRoomIdAndStartDateAfter(eq(1L), any(LocalDateTime.class)))
                .thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> roomService.deleteRoom(1L)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(roomRepository, never()).deleteById(any());
    }
}
