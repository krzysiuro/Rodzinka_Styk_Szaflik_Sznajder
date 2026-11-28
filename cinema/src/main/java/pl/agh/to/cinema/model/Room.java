package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "sale")
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String nazwa;

    @Positive
    @Column(name = "liczba_rzedow", nullable = false)
    private Integer liczbaRzedow;

    @Positive
    @Column(name = "miejsca_w_rzedzie", nullable = false)
    private Integer miejscaWRzedzie;

    @Column(name = "typ_sali", nullable = false)
    private String typSali;

    public Sala() {}

    // settery i gettery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNazwa() { return nazwa; }
    public void setNazwa(String nazwa) { this.nazwa = nazwa; }

    public Integer getLiczbaRzedow() { return liczbaRzedow; }
    public void setLiczbaRzedow(Integer liczbaRzedow) { this.liczbaRzedow = liczbaRzedow; }

    public Integer getMiejscaWRzedzie() { return miejscaWRzedzie; }
    public void setMiejscaWRzedzie(Integer miejscaWRzedzie) { this.miejscaWRzedzie = miejscaWRzedzie; }

    public String getTypSali() { return typSali; }
    public void setTypSali(String typSali) { this.typSali = typSali; }
}
