package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "seanse")
public class Seans {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sala_id", nullable = false)
    private Sala sala;

    @Column(name = "data_rozpoczecia", nullable = false)
    private LocalDateTime dataRozpoczecia;

    @Positive
    @Column(name = "cena_biletu", nullable = false, precision = 10, scale = 2)
    private BigDecimal cenaBiletu;

    @Positive
    @Column(name = "max_biletow_na_rezerwacje", nullable = false)
    private Integer maxBiletowNaRezerwacje;

    public Seans() {}

    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Sala getSala() { return sala; }
    public void setSala(Sala sala) { this.sala = sala; }

    public LocalDateTime getDataRozpoczecia() { return dataRozpoczecia; }
    public void setDataRozpoczecia(LocalDateTime dataRozpoczecia) { this.dataRozpoczecia = dataRozpoczecia; }

    public BigDecimal getCenaBiletu() { return cenaBiletu; }
    public void setCenaBiletu(BigDecimal cenaBiletu) { this.cenaBiletu = cenaBiletu; }

    public Integer getMaxBiletowNaRezerwacje() { return maxBiletowNaRezerwacje; }
    public void setMaxBiletowNaRezerwacje(Integer maxBiletowNaRezerwacje) { this.maxBiletowNaRezerwacje = maxBiletowNaRezerwacje; }
}
