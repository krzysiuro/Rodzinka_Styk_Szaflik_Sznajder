package pl.agh.to.cinema.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.agh.to.cinema.model.Film;
import pl.agh.to.cinema.model.Room;
import pl.agh.to.cinema.model.Seance;
import pl.agh.to.cinema.repository.FilmRepository;
import pl.agh.to.cinema.repository.SeanseRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SeanceServiceTest {

    @Mock
    private SeanseRepository seanseRepository;

    @Mock
    private FilmRepository filmRepository;

    @InjectMocks
    private SeanceService seanceService;

    private Film createFilm(Long id, int durationMinutes) {
        Film film = new Film();
        film.setId(id);
        film.setTimeOfPlanMin(durationMinutes);
        return film;
    }

    private Room createRoom(Long id) {
        Room room = new Room();
        room.setId(id);
        return room;
    }

    private Seance createSeance(Long id, Film film, Room room, LocalDateTime start) {
        Seance seance = new Seance();
        seance.setId(id);
        seance.setFilm(film);
        seance.setRoom(room);
        seance.setStartDate(start);
        seance.setTicketCost(BigDecimal.valueOf(25.00));
        seance.setMaxTicketReservation(10);
        return seance;
    }


    @Test
    void getSeances_SingleDate_UsesFullDayExclusiveRange() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        when(seanseRepository.searchSeance(
                date.atStartOfDay(),
                date.plusDays(1).atStartOfDay(),
                1L,
                2L
        )).thenReturn(List.of());

        seanceService.getSeances(date, null, null, 1L, 2L);

        verify(seanseRepository).searchSeance(
                LocalDateTime.of(2026, 5, 10, 0, 0),
                LocalDateTime.of(2026, 5, 11, 0, 0),
                1L,
                2L
        );
    }

    @Test
    void getSeances_DateRange_IncludesWholeEndDay() {
        LocalDate from = LocalDate.of(2026, 5, 1);
        LocalDate to = LocalDate.of(2026, 5, 5);

        seanceService.getSeances(null, from, to, null, null);

        verify(seanseRepository).searchSeance(
                LocalDateTime.of(2026, 5, 1, 0, 0),
                LocalDateTime.of(2026, 5, 6, 0, 0),
                null,
                null
        );
    }

    @Test
    void getSeances_SameFromAndTo_DoesNotTruncateDay() {
        LocalDate sameDay = LocalDate.of(2026, 5, 5);

        seanceService.getSeances(null, sameDay, sameDay, null, null);

        verify(seanseRepository).searchSeance(
                LocalDateTime.of(2026, 5, 5, 0, 0),
                LocalDateTime.of(2026, 5, 6, 0, 0),
                null,
                null
        );
    }

    @Test
    void getSeances_DateCombinedWithFromOrTo_ThrowsBadRequest() {
        LocalDate date = LocalDate.of(2026, 5, 5);

        ResponseStatusException ex1 = assertThrows(
                ResponseStatusException.class,
                () -> seanceService.getSeances(date, date, null, null, null)
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex1.getStatusCode());

        ResponseStatusException ex2 = assertThrows(
                ResponseStatusException.class,
                () -> seanceService.getSeances(date, null, date, null, null)
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex2.getStatusCode());

        verifyNoInteractions(seanseRepository);
    }

    @Test
    void getSeances_FromAfterTo_ThrowsBadRequest() {
        LocalDate from = LocalDate.of(2026, 5, 10);
        LocalDate to = LocalDate.of(2026, 5, 5);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> seanceService.getSeances(null, from, to, null, null)
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verifyNoInteractions(seanseRepository);
    }

    @Test
    void getSeances_NoDates_PassesNullsToRepository() {
        seanceService.getSeances(null, null, null, 3L, 4L);

        verify(seanseRepository).searchSeance(null, null, 3L, 4L);
    }


    @Test
    void addSeance_ValidAndNoCollision_SavesSeance() {
        Film film = createFilm(1L, 120);
        Room room = createRoom(2L);
        Seance newSeance = createSeance(null, film, room, LocalDateTime.of(2026, 5, 10, 18, 0));

        when(filmRepository.findById(1L)).thenReturn(Optional.of(film));
        when(seanseRepository.findByRoom_Id(2L)).thenReturn(List.of());
        when(seanseRepository.save(newSeance)).thenReturn(newSeance);

        Seance result = seanceService.addSeance(newSeance);

        assertEquals(newSeance, result);
        verify(seanseRepository).save(newSeance);
    }

    @Test
    void addSeance_FilmNotFound_ThrowsNotFound() {
        Film film = createFilm(99L, 120);
        Room room = createRoom(2L);
        Seance newSeance = createSeance(null, film, room, LocalDateTime.of(2026, 5, 10, 18, 0));

        when(filmRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> seanceService.addSeance(newSeance)
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(seanseRepository, never()).save(any());
    }

    @Test
    void addSeance_OverlappingTimeInSameRoom_ThrowsConflict() {
        Film film = createFilm(1L, 120);
        Room room = createRoom(2L);
        Seance existing = createSeance(10L, film, room, LocalDateTime.of(2026, 5, 10, 18, 0));
        Seance newSeance = createSeance(null, film, room, LocalDateTime.of(2026, 5, 10, 19, 0));

        when(filmRepository.findById(1L)).thenReturn(Optional.of(film));
        when(seanseRepository.findByRoom_Id(2L)).thenReturn(List.of(existing));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> seanceService.addSeance(newSeance)
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(seanseRepository, never()).save(any());
    }

    @Test
    void addSeance_BackToBackInSameRoom_DoesNotCollide() {
        Film film = createFilm(1L, 120); // 18:00 - 20:00
        Room room = createRoom(2L);
        Seance existing = createSeance(10L, film, room, LocalDateTime.of(2026, 5, 10, 18, 0));
        Seance newSeance = createSeance(null, film, room, LocalDateTime.of(2026, 5, 10, 20, 0));

        when(filmRepository.findById(1L)).thenReturn(Optional.of(film));
        when(seanseRepository.findByRoom_Id(2L)).thenReturn(List.of(existing));
        when(seanseRepository.save(newSeance)).thenReturn(newSeance);

        Seance result = seanceService.addSeance(newSeance);

        assertNotNull(result);
        verify(seanseRepository).save(newSeance);
    }


    @Test
    void updateSeance_ValidSelfOverlap_IgnoresSelfAndSaves() {
        Film film = createFilm(1L, 120);
        Room room = createRoom(2L);
        Seance existing = createSeance(10L, film, room, LocalDateTime.of(2026, 5, 10, 18, 0));
        Seance updated = createSeance(null, film, room, LocalDateTime.of(2026, 5, 10, 18, 30));

        when(seanseRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(seanseRepository.findByRoom_Id(2L)).thenReturn(List.of(existing));
        when(seanseRepository.save(existing)).thenReturn(existing);

        Seance result = seanceService.updateSeance(10L, updated);

        assertEquals(LocalDateTime.of(2026, 5, 10, 18, 30), result.getStartDate());
        verify(seanseRepository).save(existing);
    }

    @Test
    void updateSeance_NotFound_ThrowsNotFound() {
        Film film = createFilm(1L, 120);
        Room room = createRoom(2L);
        Seance updated = createSeance(null, film, room, LocalDateTime.of(2026, 5, 10, 18, 0));

        when(seanseRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> seanceService.updateSeance(99L, updated)
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(seanseRepository, never()).save(any());
    }

    @Test
    void updateSeance_CollidesWithAnotherSeance_ThrowsConflict() {
        Film film = createFilm(1L, 120);
        Room room = createRoom(2L);
        Seance existing = createSeance(10L, film, room, LocalDateTime.of(2026, 5, 10, 15, 0));
        Seance other = createSeance(11L, film, room, LocalDateTime.of(2026, 5, 10, 18, 0));
        Seance updated = createSeance(null, film, room, LocalDateTime.of(2026, 5, 10, 19, 0));

        when(seanseRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(seanseRepository.findByRoom_Id(2L)).thenReturn(List.of(existing, other));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> seanceService.updateSeance(10L, updated)
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(seanseRepository, never()).save(any());
    }

}
