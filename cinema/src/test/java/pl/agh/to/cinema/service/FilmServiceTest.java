package pl.agh.to.cinema.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.agh.to.cinema.dto.FilmRequest;
import pl.agh.to.cinema.dto.FilmResponse;
import pl.agh.to.cinema.model.Film;
import pl.agh.to.cinema.model.FilmCategory;
import pl.agh.to.cinema.repository.FilmCategoryRepository;
import pl.agh.to.cinema.repository.FilmGradeRepository;
import pl.agh.to.cinema.repository.FilmRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FilmServiceTest {

    @Mock
    private FilmRepository filmRepository;

    @Mock
    private FilmCategoryRepository filmCategoryRepository;

    @Mock
    private FilmGradeRepository filmGradeRepository;

    @InjectMocks
    private FilmService filmService;

    @Test
    void createFilm_shouldSaveFilmWithCategories() {
        FilmRequest request = request(120);

        when(filmCategoryRepository.findAllById(Set.of(1L)))
                .thenReturn(List.of(category()));

        when(filmRepository.save(any(Film.class)))
                .thenAnswer(invocation -> {
                    Film film = invocation.getArgument(0);
                    film.setId(1L);
                    return film;
                });

        FilmResponse result = filmService.createFilm(request);

        assertEquals(1L, result.id());
        assertEquals("Test Film", result.title());
        assertEquals(120, result.durationMinutes());
        assertEquals(BigDecimal.ZERO, result.averageGrade());
        assertEquals(1, result.categories().size());
        assertEquals("Horror", result.categories().get(0).name());

        verify(filmRepository).save(any(Film.class));
    }

    @Test
    void createFilm_shouldRejectMissingCategory() {
        when(filmCategoryRepository.findAllById(Set.of(1L)))
                .thenReturn(List.of());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmService.createFilm(request(120))
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(filmRepository, never()).save(any());
    }

    @Test
    void getFilmById_shouldReturnFilm() {
        when(filmRepository.findById(1L))
                .thenReturn(Optional.of(film()));

        FilmResponse result = filmService.getFilmById(1L);

        assertEquals(1L, result.id());
        assertEquals("Original Film", result.title());
        assertEquals(120, result.durationMinutes());
        assertEquals(new BigDecimal("8.00"), result.averageGrade());
    }

    @Test
    void getFilmById_shouldRejectMissingFilm() {
        when(filmRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmService.getFilmById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void updateFilm_shouldUpdateDataAndPreserveAverageGrade() {
        Film existing = film();

        when(filmRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(filmRepository.hasAssignedSeances(1L))
                .thenReturn(false);

        when(filmCategoryRepository.findAllById(Set.of(1L)))
                .thenReturn(List.of(category()));

        when(filmRepository.save(existing))
                .thenReturn(existing);

        FilmResponse result = filmService.updateFilm(1L, request(150));

        assertEquals("Test Film", result.title());
        assertEquals("Test Director", result.director());
        assertEquals("Test description", result.description());
        assertEquals(LocalDate.of(2026, 1, 15), result.premiereDate());
        assertEquals(150, result.durationMinutes());
        assertEquals(new BigDecimal("8.00"), result.averageGrade());

        verify(filmRepository).save(existing);
    }

    @Test
    void updateFilm_shouldRejectDurationChangeWithAssignedSeances() {
        when(filmRepository.findById(1L))
                .thenReturn(Optional.of(film()));

        when(filmRepository.hasAssignedSeances(1L))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmService.updateFilm(1L, request(150))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(filmRepository, never()).save(any());
    }

    @Test
    void updateFilm_shouldAllowOtherChangesWithoutDurationChange() {
        Film existing = film();

        when(filmRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(filmCategoryRepository.findAllById(Set.of(1L)))
                .thenReturn(List.of(category()));

        when(filmRepository.save(existing))
                .thenReturn(existing);

        FilmResponse result = filmService.updateFilm(1L, request(120));

        assertEquals("Test Film", result.title());
        assertEquals(120, result.durationMinutes());

        verify(filmRepository, never()).hasAssignedSeances(anyLong());
    }

    @Test
    void deleteFilm_shouldDeleteGradesBeforeFilm() {
        Film existing = film();

        when(filmRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(filmRepository.hasAssignedSeances(1L))
                .thenReturn(false);

        assertDoesNotThrow(() -> filmService.deleteFilm(1L));

        InOrder order = inOrder(filmGradeRepository, filmRepository);

        order.verify(filmGradeRepository).deleteByFilmId(1L);
        order.verify(filmGradeRepository).flush();
        order.verify(filmRepository).delete(existing);
    }

    @Test
    void deleteFilm_shouldRejectFilmWithAssignedSeances() {
        when(filmRepository.findById(1L))
                .thenReturn(Optional.of(film()));

        when(filmRepository.hasAssignedSeances(1L))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmService.deleteFilm(1L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(filmRepository, never()).delete(any());
        verifyNoInteractions(filmGradeRepository);
    }

    @Test
    void deleteFilm_shouldRejectMissingFilm() {
        when(filmRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmService.deleteFilm(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(filmRepository, never()).delete(any());
        verifyNoInteractions(filmGradeRepository);
    }

    @Test
    void getFilms_shouldPassFiltersAndPaginationToRepository() {
        when(filmRepository.findFiltered(
                any(), any(), any(), any(),
                any(), any(), any(), any(),
                any(Pageable.class)
        )).thenReturn(List.of(film()));

        List<FilmResponse> result = filmService.getFilms(
                " Test ", " ", 1L, new BigDecimal("7.0"),
                90, 150, null, null,
                1, 20, "averageGrade", "desc"
        );

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(filmRepository).findFiltered(
                eq("Test"),
                isNull(),
                eq(1L),
                eq(new BigDecimal("7.0")),
                eq(90),
                eq(150),
                isNull(),
                isNull(),
                captor.capture()
        );

        Pageable pageable = captor.getValue();

        assertEquals(1, pageable.getPageNumber());
        assertEquals(20, pageable.getPageSize());

        assertEquals(
                Sort.Direction.DESC,
                pageable.getSort()
                        .getOrderFor("averageGrade")
                        .getDirection()
        );

        assertEquals(
                Sort.Direction.ASC,
                pageable.getSort()
                        .getOrderFor("id")
                        .getDirection()
        );

        assertEquals(1, result.size());
    }

    @Test
    void getFilms_shouldRejectInvalidGrade() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmService.getFilms(
                        null, null, null, new BigDecimal("11"),
                        null, null, null, null,
                        0, 20, "id", "asc"
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(filmRepository);
    }

    @Test
    void getFilms_shouldRejectInvalidDurationRange() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmService.getFilms(
                        null, null, null, null,
                        150, 90, null, null,
                        0, 20, "id", "asc"
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(filmRepository);
    }

    @Test
    void getFilms_shouldRejectInvalidDateRange() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmService.getFilms(
                        null, null, null, null,
                        null, null,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2020, 1, 1),
                        0, 20, "id", "asc"
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(filmRepository);
    }

    @Test
    void getFilms_shouldRejectInvalidLimit() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmService.getFilms(
                        null, null, null, null,
                        null, null, null, null,
                        0, 101, "id", "asc"
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(filmRepository);
    }

    @Test
    void getFilms_shouldRejectInvalidSortField() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmService.getFilms(
                        null, null, null, null,
                        null, null, null, null,
                        0, 20, "unknown", "asc"
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(filmRepository);
    }

    private FilmRequest request(int duration) {
        return new FilmRequest(
                "Test Film",
                "Test description",
                "Test Director",
                LocalDate.of(2026, 1, 15),
                duration,
                Set.of(1L)
        );
    }

    private FilmCategory category() {
        FilmCategory category = new FilmCategory();
        category.setId(1L);
        category.setType("GENRE");
        category.setName("Horror");
        return category;
    }

    private Film film() {
        Film film = new Film();
        film.setId(1L);
        film.setTitle("Original Film");
        film.setTimeOfPlanMin(120);
        film.setAverageGrade(new BigDecimal("8.00"));
        film.setFilmCategories(Set.of(category()));
        return film;
    }
}