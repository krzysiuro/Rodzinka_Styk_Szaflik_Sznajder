package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "filmy")
public class Film {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String tytul;

    @Column(columnDefinition = "TEXT")
    private String opis;

    private String rezyser;

    @Column(name = "data_premiery")
    private LocalDate dataPremiery;

    @Column(name = "czas_trwania_min", nullable = false)
    private Integer czasTrwaniaMin;

    @Column(name = "srednia_ocen", precision = 3, scale = 2)
    private BigDecimal sredniaOcen;

    @ManyToMany
    @JoinTable(
            name = "filmy_kategorie",
            joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "kategoria_id")
    )
    private Set<KategoriaFilmu> kategorie = new HashSet<>();

    public Film() {}

    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTytul() { return tytul; }
    public void setTytul(String tytul) { this.tytul = tytul; }

    public String getOpis() { return opis; }
    public void setOpis(String opis) { this.opis = opis; }

    public String getRezyser() { return rezyser; }
    public void setRezyser(String rezyser) { this.rezyser = rezyser; }

    public LocalDate getDataPremiery() { return dataPremiery; }
    public void setDataPremiery(LocalDate dataPremiery) { this.dataPremiery = dataPremiery; }

    public Integer getCzasTrwaniaMin() { return czasTrwaniaMin; }
    public void setCzasTrwaniaMin(Integer czasTrwaniaMin) { this.czasTrwaniaMin = czasTrwaniaMin; }

    public BigDecimal getSredniaOcen() { return sredniaOcen; }
    public void setSredniaOcen(BigDecimal sredniaOcen) { this.sredniaOcen = sredniaOcen; }

    public Set<KategoriaFilmu> getKategorie() { return kategorie; }
    public void setKategorie(Set<KategoriaFilmu> kategorie) { this.kategorie = kategorie; }
}
