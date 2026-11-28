package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Film")
public class Film {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String director;

    @Column(name = "premier_data")
    private LocalDate premierData;

    @Column(name = "time_of_play_min", nullable = false)
    private Integer timeOfPlanMin;

    @Column(name = "average_grade", precision = 3, scale = 2)
    private BigDecimal averageGrade;

    @ManyToMany
    @JoinTable(
            name = "film_categories",
            joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "kategoria_id")
    )
    private Set<FilmCategory> filmCategories = new HashSet<>();

    public Film() {}

    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }

    public LocalDate getPremierData() { return premierData; }
    public void setPremierData(LocalDate premierData) { this.premierData = premierData; }

    public Integer getTimeOfPlanMin() { return timeOfPlanMin; }
    public void setTimeOfPlanMin(Integer timeOfPlanMin) { this.timeOfPlanMin = timeOfPlanMin; }

    public BigDecimal getAverageGrade() { return averageGrade; }
    public void setAverageGrade(BigDecimal averageGrade) { this.averageGrade = averageGrade; }

    public Set<FilmCategory> getFilmCategories() { return filmCategories; }
    public void setFilmCategories(Set<FilmCategory> filmCategories) { this.filmCategories = filmCategories; }
}
