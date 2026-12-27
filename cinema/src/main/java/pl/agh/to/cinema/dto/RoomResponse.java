package pl.agh.to.cinema.dto;

import pl.agh.to.cinema.model.Room;

public record RoomResponse(
        Long id,
        String name,
        Integer numberOfRows,
        Integer numbersInARow,
        Integer capacity,
        String typeOfRoom
) {
    public static RoomResponse from(Room room) {
        int rows = room.getNumberOfRows() != null ? room.getNumberOfRows() : 0;
        int seats = room.getNumbersInARow() != null ? room.getNumbersInARow() : 0;
        return new RoomResponse(
                room.getId(),
                room.getName(),
                room.getNumberOfRows(),
                room.getNumbersInARow(),
                rows * seats,
                room.getTypeOfRoom()
        );
    }
}
