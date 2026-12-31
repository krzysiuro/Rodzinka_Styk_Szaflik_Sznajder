package pl.agh.to.cinema.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.agh.to.cinema.dto.FilmCategoryRequest;
import pl.agh.to.cinema.dto.FilmCategoryResponse;
import pl.agh.to.cinema.model.FilmCategory;
import pl.agh.to.cinema.repository.FilmCategoryRepository;
import pl.agh.to.cinema.repository.FilmRepository;

import java.util.List;
import java.util.Locale;

@Service
public class FilmCategoryService {

    private final FilmCategoryRepository filmCategoryRepository;
    private final FilmRepository filmRepository;

    public FilmCategoryService(
            FilmCategoryRepository filmCategoryRepository,
            FilmRepository filmRepository
    ) {
        this.filmCategoryRepository = filmCategoryRepository;
        this.filmRepository = filmRepository;
    }

    @Transactional
    public FilmCategoryResponse createCategory(
            FilmCategoryRequest request
    ) {
        String type = normalizeType(request.type());
        String name = request.name().trim();

        if (filmCategoryRepository
                .existsByTypeIgnoreCaseAndNameIgnoreCase(type, name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category already exists"
            );
        }

        FilmCategory category = new FilmCategory();
        category.setType(type);
        category.setName(name);

        return FilmCategoryResponse.from(
                filmCategoryRepository.save(category)
        );
    }

    @Transactional(readOnly = true)
    public List<FilmCategoryResponse> getCategories() {
        return filmCategoryRepository.findAll()
                .stream()
                .map(FilmCategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public FilmCategoryResponse getCategoryById(Long id) {
        return FilmCategoryResponse.from(findCategory(id));
    }

    @Transactional
    public FilmCategoryResponse updateCategory(
            Long id,
            FilmCategoryRequest request
    ) {
        FilmCategory category = findCategory(id);

        String type = normalizeType(request.type());
        String name = request.name().trim();

        if (filmCategoryRepository
                .existsByTypeIgnoreCaseAndNameIgnoreCaseAndIdNot(
                        type, name, id
                )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category already exists"
            );
        }

        category.setType(type);
        category.setName(name);

        return FilmCategoryResponse.from(
                filmCategoryRepository.save(category)
        );
    }

    @Transactional
    public void deleteCategory(Long id) {
        FilmCategory category = findCategory(id);

        if (filmRepository.existsByFilmCategories_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete category assigned to films"
            );
        }

        filmCategoryRepository.delete(category);
    }

    private FilmCategory findCategory(Long id) {
        return filmCategoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category with id: " + id + " not found"
                ));
    }

    private String normalizeType(String type) {
        return type.trim().toUpperCase(Locale.ROOT);
    }
}