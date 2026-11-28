package pl.agh.to.cinema.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rezerwacje")
public class Rezerwacja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "uzytkownik_id", nullable = false)
    private Uzytkownik uzytkownik;

    @ManyToOne(optional = false)
    @JoinColumn(name = "seans_id", nullable = false)
    private Seans seans;

    @Column(name = "data_rezerwacji", nullable = false)
    private LocalDateTime dataRezerwacji = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusRezerwacji status;

    @Column(name = "kwota_calkowita", nullable = false, precision = 10, scale = 2)
    private BigDecimal kwotaCalkowita;

    @OneToMany(mappedBy = "rezerwacja", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SzczegolyRezerwacji> szczegoly = new ArrayList<>();

    public Rezerwacja() {}

    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Uzytkownik getUzytkownik() { return uzytkownik; }
    public void setUzytkownik(Uzytkownik uzytkownik) { this.uzytkownik = uzytkownik; }

    public Seans getSeans() { return seans; }
    public void setSeans(Seans seans) { this.seans = seans; }

    public LocalDateTime getDataRezerwacji() { return dataRezerwacji; }
    public void setDataRezerwacji(LocalDateTime dataRezerwacji) { this.dataRezerwacji = dataRezerwacji; }

    public StatusRezerwacji getStatus() { return status; }
    public void setStatus(StatusRezerwacji status) { this.status = status; }

    public BigDecimal getKwotaCalkowita() { return kwotaCalkowita; }
    public void setKwotaCalkowita(BigDecimal kwotaCalkowita) { this.kwotaCalkowita = kwotaCalkowita; }

    public List<SzczegolyRezerwacji> getSzczegoly() { return szczegoly; }
    public void setSzczegoly(List<SzczegolyRezerwacji> szczegoly) { this.szczegoly = szczegoly; }
}
