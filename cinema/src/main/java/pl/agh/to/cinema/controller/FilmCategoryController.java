package pl.agh.to.cinema.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.agh.to.cinema.dto.FilmCategoryRequest;
import pl.agh.to.cinema.dto.FilmCategoryResponse;
import pl.agh.to.cinema.service.FilmCategoryService;

import java.util.List;

@RestController
@RequestMapping("/film-categories")
public class FilmCategoryController {

    private final FilmCategoryService filmCategoryService;

    public FilmCategoryController(
            FilmCategoryService filmCategoryService
    ) {
        this.filmCategoryService = filmCategoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public FilmCategoryResponse createCategory(
            @Valid @RequestBody FilmCategoryRequest request
    ) {
        return filmCategoryService.createCategory(request);
    }

    @GetMapping
    public List<FilmCategoryResponse> getCategories() {
        return filmCategoryService.getCategories();
    }

    @GetMapping("/{id}")
    public FilmCategoryResponse getCategoryById(
            @PathVariable Long id
    ) {
        return filmCategoryService.getCategoryById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public FilmCategoryResponse updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody FilmCategoryRequest request
    ) {
        return filmCategoryService.updateCategory(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteCategory(@PathVariable Long id) {
        filmCategoryService.deleteCategory(id);
    }
}