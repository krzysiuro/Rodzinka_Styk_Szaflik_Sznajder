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
public class OcenaFilmu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "uzytkownik_id", nullable = false)
    private Uzytkownik uzytkownik;

    @ManyToOne(optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @Min(1)
    @Max(10)
    @Column(nullable = false)
    private Integer ocena;

    @Column(name = "data_wystawienia", nullable = false)
    private LocalDateTime dataWystawienia = LocalDateTime.now();

    public OcenaFilmu() {}

    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Uzytkownik getUzytkownik() { return uzytkownik; }
    public void setUzytkownik(Uzytkownik uzytkownik) { this.uzytkownik = uzytkownik; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Integer getOcena() { return ocena; }
    public void setOcena(Integer ocena) { this.ocena = ocena; }

    public LocalDateTime getDataWystawienia() { return dataWystawienia; }
    public void setDataWystawienia(LocalDateTime dataWystawienia) { this.dataWystawienia = dataWystawienia; }
}
