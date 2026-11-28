package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "oceny_filmow",
        uniqueConstraints = @UniqueConstraint(columnNames = {"uzytkownik_id", "film_id"})
)
public class FilmGrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "uzytkownik_id", nullable = false)
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @Min(1)
    @Max(10)
    @Column(nullable = false)
    private Integer grade;

    @Column(name = "date_of_grade", nullable = false)
    private LocalDateTime dateOfGrade = LocalDateTime.now();

    public FilmGrade() {}

    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUzytkownik() { return user; }
    public void setUzytkownik(User user) { this.user = user; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Integer getGrade() { return grade; }
    public void setGrade(Integer grade) { this.grade = grade; }

    public LocalDateTime getDateOfGrade() { return dateOfGrade; }
    public void setDateOfGrade(LocalDateTime dateOfGrade) { this.dateOfGrade = dateOfGrade; }
}
