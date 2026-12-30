package pl.agh.to.cinema.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class FilmService {

    private final FilmRepository filmRepository;
    private final FilmCategoryRepository filmCategoryRepository;
    private final FilmGradeRepository filmGradeRepository;

    public FilmService(
            FilmRepository filmRepository,
            FilmCategoryRepository filmCategoryRepository,
            FilmGradeRepository filmGradeRepository
    ) {
        this.filmRepository = filmRepository;
        this.filmCategoryRepository = filmCategoryRepository;
        this.filmGradeRepository = filmGradeRepository;
    }

    @Transactional
    public FilmResponse createFilm(FilmRequest request) {
        Film film = new Film();

        applyFilmData(film, request);
        film.setAverageGrade(BigDecimal.ZERO);

        return FilmResponse.from(filmRepository.save(film));
    }

    private void applyFilmData(Film film, FilmRequest request) {
        film.setTitle(request.title().trim());
        film.setDescription(request.description());
        film.setDirector(request.director());
        film.setPremierData(request.premiereDate());
        film.setTimeOfPlanMin(request.durationMinutes());
        film.setFilmCategories(findCategories(request.categoryIds()));
    }

    private Set<FilmCategory> findCategories(Set<Long> categoryIds) {
        List<FilmCategory> categories =
                filmCategoryRepository.findAllById(categoryIds);

        if (categories.size() != categoryIds.size()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "One or more film categories not found"
            );
        }

        return new HashSet<>(categories);
    }

    @Transactional(readOnly = true)
    public List<FilmResponse> getFilms(
            String title,
            String director,
            Long categoryId,
            BigDecimal minAverageGrade,
            Integer minDuration,
            Integer maxDuration,
            LocalDate premiereFrom,
            LocalDate premiereTo,
            int page,
            int limit,
            String sortBy,
            String direction
    ) {
        if (categoryId != null && categoryId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category id must be positive"
            );
        }

        if (minAverageGrade != null &&
                (minAverageGrade.compareTo(BigDecimal.ZERO) < 0
                        || minAverageGrade.compareTo(BigDecimal.TEN) > 0)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Average grade must be between 0 and 10"
            );
        }

        if ((minDuration != null && minDuration <= 0)
                || (maxDuration != null && maxDuration <= 0)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duration must be positive"
            );
        }

        if (minDuration != null && maxDuration != null
                && minDuration > maxDuration) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum duration cannot exceed maximum duration"
            );
        }

        if (premiereFrom != null && premiereTo != null
                && premiereFrom.isAfter(premiereTo)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid premiere date range"
            );
        }

        Pageable pageable = createPageable(
                page, limit, sortBy, direction
        );

        return filmRepository.findFiltered(
                        normalizeFilter(title),
                        normalizeFilter(director),
                        categoryId,
                        minAverageGrade,
                        minDuration,
                        maxDuration,
                        premiereFrom,
                        premiereTo,
                        pageable

                )
                .stream()
                .map(FilmResponse::from)
                .toList();
    }

    private String normalizeFilter(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    private Pageable createPageable(
            int page,
            int limit,
            String sortBy,
            String direction
    ) {
        if (page < 0 || limit < 1 || limit > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or limit"
            );
        }

        String property = switch (sortBy) {
            case "id" -> "id";
            case "title" -> "title";
            case "director" -> "director";
            case "premiereDate" -> "premierData";
            case "durationMinutes" -> "timeOfPlanMin";
            case "averageGrade" -> "averageGrade";

            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field"
            );
        };

        Sort.Direction sortDirection;

        if ("asc".equalsIgnoreCase(direction)) {
            sortDirection = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(direction)) {
            sortDirection = Sort.Direction.DESC;
        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting direction"
            );
        }

        Sort sort = Sort.by(sortDirection, property);

        if (!"id".equals(property)) {
            sort = sort.and(Sort.by("id"));
        }

        return PageRequest.of(page, limit, sort);
    }

    @Transactional(readOnly = true)
    public FilmResponse getFilmById(Long id) {
        return FilmResponse.from(findFilm(id));
    }

    private Film findFilm(Long id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Film with id: " + id + " not found"
                ));
    }

    @Transactional
    public FilmResponse updateFilm(Long id, FilmRequest request) {
        Film film = findFilm(id);

        if (!Objects.equals(
                film.getTimeOfPlanMin(),
                request.durationMinutes()
        ) && filmRepository.hasAssignedSeances(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot change duration of film with assigned seances"
            );
        }

        applyFilmData(film, request);

        return FilmResponse.from(filmRepository.save(film));
    }

    @Transactional
    public void deleteFilm(Long id) {
        Film film = findFilm(id);

        if (filmRepository.hasAssignedSeances(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete film with assigned seances"
            );
        }

        filmGradeRepository.deleteByFilmId(id);
        filmGradeRepository.flush();

        filmRepository.delete(film);
    }
}