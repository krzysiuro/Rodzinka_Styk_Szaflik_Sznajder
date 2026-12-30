package pl.agh.to.cinema.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.agh.to.cinema.dto.FilmCategoryRequest;
import pl.agh.to.cinema.dto.FilmCategoryResponse;
import pl.agh.to.cinema.model.FilmCategory;
import pl.agh.to.cinema.repository.FilmCategoryRepository;
import pl.agh.to.cinema.repository.FilmRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FilmCategoryServiceTest {

    @Mock
    private FilmCategoryRepository filmCategoryRepository;

    @Mock
    private FilmRepository filmRepository;

    @InjectMocks
    private FilmCategoryService filmCategoryService;

    @Test
    void createCategory_shouldSaveAndNormalizeData() {
        FilmCategoryRequest request =
                new FilmCategoryRequest(" genre ", " Horror ");

        when(filmCategoryRepository.save(any(FilmCategory.class)))
                .thenAnswer(invocation -> {
                    FilmCategory category = invocation.getArgument(0);
                    category.setId(1L);
                    return category;
                });

        FilmCategoryResponse response =
                filmCategoryService.createCategory(request);

        assertEquals(1L, response.id());
        assertEquals("GENRE", response.type());
        assertEquals("Horror", response.name());

        verify(filmCategoryRepository)
                .existsByTypeIgnoreCaseAndNameIgnoreCase("GENRE", "Horror");
        verify(filmCategoryRepository).save(any(FilmCategory.class));
    }

    @Test
    void createCategory_shouldRejectDuplicate() {
        FilmCategoryRequest request =
                new FilmCategoryRequest("GENRE", "Horror");

        when(filmCategoryRepository
                .existsByTypeIgnoreCaseAndNameIgnoreCase("GENRE", "Horror"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmCategoryService.createCategory(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(filmCategoryRepository, never()).save(any());
    }

    @Test
    void getCategories_shouldReturnAllCategories() {
        when(filmCategoryRepository.findAll())
                .thenReturn(List.of(
                        category(1L, "GENRE", "Horror"),
                        category(2L, "GENRE", "Komedia")
                ));

        List<FilmCategoryResponse> result =
                filmCategoryService.getCategories();

        assertEquals(2, result.size());
        assertEquals("Horror", result.get(0).name());
        assertEquals("Komedia", result.get(1).name());
    }

    @Test
    void getCategoryById_shouldReturnCategory() {
        when(filmCategoryRepository.findById(1L))
                .thenReturn(Optional.of(
                        category(1L, "GENRE", "Horror")
                ));

        FilmCategoryResponse result =
                filmCategoryService.getCategoryById(1L);

        assertEquals(1L, result.id());
        assertEquals("Horror", result.name());
    }

    @Test
    void getCategoryById_shouldRejectMissingCategory() {
        when(filmCategoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmCategoryService.getCategoryById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void updateCategory_shouldUpdateData() {
        FilmCategory existing =
                category(1L, "GENRE", "Horror");

        when(filmCategoryRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(filmCategoryRepository.save(existing))
                .thenReturn(existing);

        FilmCategoryResponse result =
                filmCategoryService.updateCategory(
                        1L,
                        new FilmCategoryRequest("genre", "Thriller")
                );

        assertEquals("GENRE", result.type());
        assertEquals("Thriller", result.name());

        verify(filmCategoryRepository).save(existing);
    }

    @Test
    void updateCategory_shouldRejectDuplicate() {
        FilmCategory existing =
                category(1L, "GENRE", "Horror");

        when(filmCategoryRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(filmCategoryRepository
                .existsByTypeIgnoreCaseAndNameIgnoreCaseAndIdNot(
                        "GENRE", "Komedia", 1L
                ))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmCategoryService.updateCategory(
                        1L,
                        new FilmCategoryRequest("GENRE", "Komedia")
                )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(filmCategoryRepository, never()).save(any());
    }

    @Test
    void deleteCategory_shouldDeleteUnusedCategory() {
        FilmCategory existing =
                category(1L, "GENRE", "Horror");

        when(filmCategoryRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(filmRepository.existsByFilmCategories_Id(1L))
                .thenReturn(false);

        assertDoesNotThrow(
                () -> filmCategoryService.deleteCategory(1L)
        );

        verify(filmCategoryRepository).delete(existing);
    }

    @Test
    void deleteCategory_shouldRejectAssignedCategory() {
        when(filmCategoryRepository.findById(1L))
                .thenReturn(Optional.of(
                        category(1L, "GENRE", "Horror")
                ));

        when(filmRepository.existsByFilmCategories_Id(1L))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmCategoryService.deleteCategory(1L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(filmCategoryRepository, never()).delete(any());
    }

    @Test
    void deleteCategory_shouldRejectMissingCategory() {
        when(filmCategoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> filmCategoryService.deleteCategory(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(filmCategoryRepository, never()).delete(any());
    }

    private FilmCategory category(Long id, String type, String name) {
        FilmCategory category = new FilmCategory();
        category.setId(id);
        category.setType(type);
        category.setName(name);
        return category;
    }
}